package com.fudn.brainery.application.service;

import com.fudn.brainery.application.mapper.UserMapper;
import com.fudn.brainery.domain.enumtype.RoleName;
import com.fudn.brainery.domain.enumtype.UserStatus;
import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.exception.UnauthorizedException;
import com.fudn.brainery.domain.repository.RefreshTokenRepository;
import com.fudn.brainery.domain.repository.RoleRepository;
import com.fudn.brainery.domain.repository.UserDeviceRepository;
import com.fudn.brainery.domain.repository.UserRepository;
import com.fudn.brainery.domain.repository.UserRoleRepository;
import com.fudn.brainery.infrastructure.persistence.entity.RefreshTokenEntity;
import com.fudn.brainery.infrastructure.persistence.entity.RoleEntity;
import com.fudn.brainery.infrastructure.persistence.entity.UserDeviceEntity;
import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import com.fudn.brainery.infrastructure.persistence.entity.UserRoleEntity;
import com.fudn.brainery.infrastructure.security.JwtService;
import com.fudn.brainery.presentation.request.DeviceInfoRequest;
import com.fudn.brainery.presentation.request.LoginRequest;
import com.fudn.brainery.presentation.request.LogoutRequest;
import com.fudn.brainery.presentation.request.RefreshTokenRequest;
import com.fudn.brainery.presentation.request.RegisterRequest;
import com.fudn.brainery.presentation.response.TokenResponse;
import com.fudn.brainery.presentation.response.UserResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserDeviceRepository userDeviceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final MessageService messageService;
    private final AuditLogService auditLogService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            RefreshTokenRepository refreshTokenRepository,
            UserDeviceRepository userDeviceRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper,
            MessageService messageService,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userDeviceRepository = userDeviceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.messageService = messageService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(messageService, "duplicate.user_exists");
        }

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID().toString());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);

        RoleEntity role = roleRepository.findByName(RoleName.STUDENT)
                .orElseGet(() -> {
                    RoleEntity newRole = new RoleEntity();
                    newRole.setId(UUID.randomUUID().toString());
                    newRole.setName(RoleName.STUDENT);
                    return roleRepository.save(newRole);
                });

        UserRoleEntity userRole = new UserRoleEntity();
        userRole.setId(UUID.randomUUID().toString());
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.save(userRole);

        if (request.getDeviceInfo() != null) {
            upsertDevice(user, request.getDeviceInfo());
        }

        return userMapper.toResponse(userRepository.findByIdWithRoles(user.getId())
                .orElseThrow(() -> new NotFoundException(messageService, "not_found.user")));
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailWithRoles(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException(messageService, "unauthorized.invalid_credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException(messageService, "unauthorized.invalid_credentials");
        }

        if (user.getStatus() == UserStatus.BANNED) {
            throw new UnauthorizedException(messageService, "unauthorized.user_banned");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        if (request.getDeviceInfo() != null) {
            upsertDevice(user, request.getDeviceInfo());
        }

        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = generateRefreshToken();
        String refreshTokenHash = hashToken(refreshToken);

        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setId(UUID.randomUUID().toString());
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setTokenHash(refreshTokenHash);
        refreshTokenEntity.setExpiresAt(Instant.now().plusMillis(jwtService.getRefreshTokenExpirationMs()));
        refreshTokenRepository.save(refreshTokenEntity);
        auditLogService.record(user.getEmail(), parseUuid(user.getId()), "LOGIN", "User", user.getId(), "User logged in");

        return new TokenResponse(accessToken, refreshToken, "Bearer", jwtService.getAccessTokenExpirationMs());
    }

    @Transactional
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        if (request.getRefreshToken() == null || request.getRefreshToken().isBlank()) {
            throw new BadRequestException(messageService, "bad_request.refresh_token_required");
        }

        String tokenHash = hashToken(request.getRefreshToken());
        RefreshTokenEntity token = refreshTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new UnauthorizedException(messageService, "unauthorized.invalid_refresh_token"));

        if (!tokenHash.equals(token.getTokenHash())) {
            throw new UnauthorizedException(messageService, "unauthorized.invalid_refresh_token");
        }

        if (token.getRevokedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException(messageService, "unauthorized.refresh_token_expired");
        }

        String accessToken = jwtService.generateAccessToken(token.getUser().getEmail());
        return new TokenResponse(accessToken, request.getRefreshToken(), "Bearer", jwtService.getAccessTokenExpirationMs());
    }

    @Transactional
    public void logout(LogoutRequest request) {
        if (request.getRefreshToken() == null || request.getRefreshToken().isBlank()) {
            throw new BadRequestException(messageService, "bad_request.refresh_token_required");
        }

        String tokenHash = hashToken(request.getRefreshToken());
        RefreshTokenEntity token = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new NotFoundException(messageService, "not_found.refresh_token"));
        token.setRevokedAt(Instant.now());
        refreshTokenRepository.save(token);
        auditLogService.record(token.getUser().getEmail(), parseUuid(token.getUser().getId()), "LOGOUT", "User", token.getUser().getId(), "User logged out");
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String email) {
        UserEntity user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new NotFoundException(messageService, "not_found.user"));
        return userMapper.toResponse(user);
    }

    private void upsertDevice(UserEntity user, DeviceInfoRequest request) {
        if (request.getDeviceId() == null || request.getDeviceId().isBlank()) {
            return;
        }

        UserDeviceEntity device = userDeviceRepository.findByUserIdAndDeviceId(user.getId(), request.getDeviceId())
                .orElseGet(() -> {
                    UserDeviceEntity newDevice = new UserDeviceEntity();
                    newDevice.setId(UUID.randomUUID().toString());
                    newDevice.setUser(user);
                    newDevice.setDeviceId(request.getDeviceId());
                    return newDevice;
                });

        device.setDeviceToken(request.getDeviceToken());
        device.setPlatform(request.getPlatform());
        device.setUserAgent(request.getUserAgent());
        device.setLastSeenAt(Instant.now());
        userDeviceRepository.save(device);
    }

    private UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (Exception ex) {
            return null;
        }
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception ex) {
            throw new BadRequestException(messageService, "bad_request.token_hash_failed");
        }
    }
}

package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.LookupRequest;
import com.fudn.brainery.presentation.response.LookupResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminLookupService {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public AdminLookupService(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    public List<LookupResponse> categories() {
        return jdbcTemplate.query(
                "SELECT category_id, name, slug FROM categories ORDER BY name",
                Map.of(),
                (rs, rowNum) -> mapLookup(rs, "category_id")
        );
    }

    public List<LookupResponse> tags() {
        return jdbcTemplate.query(
                "SELECT tag_id, name, slug FROM tags ORDER BY name",
                Map.of(),
                (rs, rowNum) -> mapLookup(rs, "tag_id")
        );
    }

    @Transactional
    public LookupResponse createCategory(LookupRequest request) {
        UUID id = UUID.randomUUID();
        try {
            jdbcTemplate.update(
                    "INSERT INTO categories (category_id, name, slug) VALUES (:id, :name, :slug)",
                    params(id, request)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(messageResolver, "duplicate.lookup");
        }
        return findCategory(id);
    }

    @Transactional
    public LookupResponse updateCategory(UUID id, LookupRequest request) {
        ensureExists("categories", "category_id", id);
        try {
            jdbcTemplate.update(
                    "UPDATE categories SET name = :name, slug = :slug WHERE category_id = :id",
                    params(id, request)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(messageResolver, "duplicate.lookup");
        }
        return findCategory(id);
    }

    @Transactional
    public void deleteCategory(UUID id) {
        ensureExists("categories", "category_id", id);
        try {
            jdbcTemplate.update(
                    "DELETE FROM categories WHERE category_id = :id",
                    Map.of("id", id.toString())
            );
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException(messageResolver, "conflict.category_in_use");
        }
    }

    @Transactional
    public LookupResponse createTag(LookupRequest request) {
        UUID id = UUID.randomUUID();
        try {
            jdbcTemplate.update(
                    "INSERT INTO tags (tag_id, name, slug) VALUES (:id, :name, :slug)",
                    params(id, request)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(messageResolver, "duplicate.lookup");
        }
        return findTag(id);
    }

    @Transactional
    public LookupResponse updateTag(UUID id, LookupRequest request) {
        ensureExists("tags", "tag_id", id);
        try {
            jdbcTemplate.update(
                    "UPDATE tags SET name = :name, slug = :slug WHERE tag_id = :id",
                    params(id, request)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(messageResolver, "duplicate.lookup");
        }
        return findTag(id);
    }

    @Transactional
    public void deleteTag(UUID id) {
        ensureExists("tags", "tag_id", id);
        try {
            jdbcTemplate.update(
                    "DELETE FROM tags WHERE tag_id = :id",
                    Map.of("id", id.toString())
            );
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException(messageResolver, "conflict.tag_in_use");
        }
    }

    private LookupResponse findCategory(UUID id) {
        return findOne("categories", "category_id", id);
    }

    private LookupResponse findTag(UUID id) {
        return findOne("tags", "tag_id", id);
    }

    private LookupResponse findOne(String table, String idColumn, UUID id) {
        List<LookupResponse> rows = jdbcTemplate.query(
                "SELECT %s, name, slug FROM %s WHERE %s = :id".formatted(idColumn, table, idColumn),
                Map.of("id", id.toString()),
                (rs, rowNum) -> mapLookup(rs, idColumn)
        );
        if (rows.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.resource");
        }
        return rows.getFirst();
    }

    private void ensureExists(String table, String idColumn, UUID id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM %s WHERE %s = :id".formatted(table, idColumn),
                Map.of("id", id.toString()),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.resource");
        }
    }

    private MapSqlParameterSource params(UUID id, LookupRequest request) {
        return new MapSqlParameterSource()
                .addValue("id", id.toString())
                .addValue("name", request.name().trim())
                .addValue("slug", request.slug().trim());
    }

    private LookupResponse mapLookup(ResultSet rs, String idColumn) throws SQLException {
        return new LookupResponse(
                UUID.fromString(rs.getString(idColumn)),
                rs.getString("name"),
                rs.getString("slug")
        );
    }
}

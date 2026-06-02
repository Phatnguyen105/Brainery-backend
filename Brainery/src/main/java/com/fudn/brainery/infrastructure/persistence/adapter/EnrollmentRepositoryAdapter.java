package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.model.Enrollment;
import com.fudn.brainery.domain.repository.EnrollmentRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Provides the Spring bean for enrollment persistence operations.
 * Replace the placeholders with JPA-backed implementations when the enrollments module is added.
 */
@Repository
public class EnrollmentRepositoryAdapter implements EnrollmentRepository {

    /**
     * Outlines the duplicate-enrollment lookup.
     */
    @Override
    public Optional<Enrollment> findByUserIdAndCourseId(UUID userId, UUID courseId) {
        throw new UnsupportedOperationException("Enrollment lookup is not implemented yet");
    }

    /**
     * Outlines persistence of a granted course enrollment.
     */
    @Override
    public Enrollment save(Enrollment enrollment) {
        throw new UnsupportedOperationException("Enrollment persistence is not implemented yet");
    }
}

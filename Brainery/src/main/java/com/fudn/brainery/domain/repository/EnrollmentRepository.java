package com.fudn.brainery.domain.repository;

import com.fudn.brainery.domain.model.Enrollment;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines persistence operations for course enrollments.
 * The infrastructure adapter must implement the actual database queries.
 */
public interface EnrollmentRepository {

    /**
     * Finds an existing enrollment to prevent duplicate lesson access grants.
     */
    Optional<Enrollment> findByUserIdAndCourseId(UUID userId, UUID courseId);

    /**
     * Persists a new enrollment after business validation succeeds.
     */
    Enrollment save(Enrollment enrollment);
}

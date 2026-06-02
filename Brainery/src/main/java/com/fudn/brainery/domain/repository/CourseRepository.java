package com.fudn.brainery.domain.repository;

import com.fudn.brainery.domain.model.CourseEnrollmentInfo;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines course lookups needed by enrollment business rules.
 * The infrastructure adapter must implement the actual database query.
 */
public interface CourseRepository {

    /**
     * Finds the minimal course information needed to validate a direct enrollment request.
     */
    Optional<CourseEnrollmentInfo> findEnrollmentInfoById(UUID courseId);
}

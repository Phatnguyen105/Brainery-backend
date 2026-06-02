package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.model.CourseEnrollmentInfo;
import com.fudn.brainery.domain.repository.CourseRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Provides the Spring bean for course enrollment lookups.
 * Replace the placeholder with a JPA-backed implementation when the courses module is added.
 */
@Repository
public class CourseRepositoryAdapter implements CourseRepository {

    /**
     * Outlines the course lookup required before direct enrollment.
     */
    @Override
    public Optional<CourseEnrollmentInfo> findEnrollmentInfoById(UUID courseId) {
        throw new UnsupportedOperationException("Course enrollment lookup is not implemented yet");
    }
}

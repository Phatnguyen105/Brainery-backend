package com.fudn.brainery.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Contains the minimum course data required to decide whether direct enrollment is allowed.
 */
public class CourseEnrollmentInfo {

    private UUID id;
    private boolean published;
    private BigDecimal price;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Returns whether this course can bypass checkout because it has no payable amount.
     */
    public boolean isFree() {
        return price == null || BigDecimal.ZERO.compareTo(price) == 0;
    }
}

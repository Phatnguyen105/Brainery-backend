package com.fudn.brainery.domain.repository;

import java.util.Optional;

public interface BaseRepository<T, ID> {
    Optional<T> findById(ID id);
    T save(T model);
    void deleteById(ID id);
    boolean existsById(ID id);
}

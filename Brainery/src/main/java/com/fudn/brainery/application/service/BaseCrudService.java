package com.fudn.brainery.application.service;

public abstract class BaseCrudService<T, ID> {

    public abstract T getById(ID id);

    public abstract T create(T model);

    public abstract T update(ID id, T model);

    public abstract void delete(ID id);
}

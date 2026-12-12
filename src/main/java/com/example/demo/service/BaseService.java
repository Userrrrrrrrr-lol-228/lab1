package com.example.demo.service;

import com.example.demo.model.BaseEntity;
import com.example.demo.repository.InMemoryRepository;

import java.util.List;
import java.util.NoSuchElementException;

public abstract class BaseService<T extends BaseEntity> {

    // Все сервисы используют одну блокировку для операций со связанными записями.
    protected static final Object DATA_LOCK = new Object();
    protected final InMemoryRepository<T> repository;

    protected BaseService(InMemoryRepository<T> repository) {
        this.repository = repository;
    }

    public List<T> getAll() {
        synchronized (DATA_LOCK) {
            return repository.findAll();
        }
    }

    public T getById(Long id) {
        synchronized (DATA_LOCK) {
            T item = repository.findById(id);
            if (item == null) {
                throw new NoSuchElementException("Запись с id " + id + " не найдена");
            }
            return item;
        }
    }

    protected void checkReference(InMemoryRepository<?> relatedRepository, Long id, String field) {
        if (id == null || relatedRepository.findById(id) == null) {
            throw new IllegalArgumentException("Поле " + field + " должно ссылаться на существующую запись");
        }
    }
}

package com.example.demo.service;

import com.example.demo.model.BaseEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

// Проверки и связанные изменения выполняются в одной транзакции.
@Transactional(isolation = Isolation.SERIALIZABLE)
public abstract class BaseService<T extends BaseEntity> {

    protected final JpaRepository<T, Long> repository;

    protected BaseService(JpaRepository<T, Long> repository) {
        this.repository = repository;
    }

    public List<T> getAll() {
        return repository.findAll(Sort.by("id"));
    }

    public T getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Запись с id " + id + " не найдена"));
    }

    protected static <R> R related(JpaRepository<R, Long> repository, Long id, String field) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите поле " + field);
        }
        return repository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Поле " + field + " должно ссылаться на существующую запись"));
    }

    protected static void requireState(boolean condition, String message) {
        if (!condition) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    protected static void validateText(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 255) {
            throw new IllegalArgumentException("Поле " + field + " должно содержать от 1 до 255 символов");
        }
    }

    protected static void validateNumber(Double value, String field) {
        if (value == null || !Double.isFinite(value)) {
            throw new IllegalArgumentException("Укажите конечное число в поле " + field);
        }
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}

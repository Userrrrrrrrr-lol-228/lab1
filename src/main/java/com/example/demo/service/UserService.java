package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService extends BaseService<User> {

    public UserService(UserRepository repository) {
        super(repository);
    }

    public User create(User data) {
        validateText(data.name, "name");
        data.id = null;
        return repository.save(data);
    }

    public User update(Long id, User data) {
        User current = getById(id);
        if (data.name != null) {
            validateText(data.name, "name");
            current.name = data.name;
        }
        return current;
    }
}

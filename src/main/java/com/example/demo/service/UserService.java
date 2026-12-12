package com.example.demo.service;

import com.example.demo.model.Sample;
import com.example.demo.model.User;
import com.example.demo.repository.SampleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService extends BaseService<User> {

    private final SampleRepository sampleRepository;
    private final SampleService sampleService;

    public UserService(UserRepository repository,
                       SampleRepository sampleRepository,
                       SampleService sampleService) {
        super(repository);
        this.sampleRepository = sampleRepository;
        this.sampleService = sampleService;
    }

    public User create(User data) {
        synchronized (DATA_LOCK) {
            data.id = null;
            return repository.save(data);
        }
    }

    public User update(Long id, User data) {
        synchronized (DATA_LOCK) {
            User current = getById(id);
            data.id = id;
            if (data.name == null) {
                data.name = current.name;
            }
            return repository.save(data);
        }
    }

    public void delete(Long id) {
        synchronized (DATA_LOCK) {
            getById(id);
            for (Sample sample : sampleRepository.findByCustomerId(id)) {
                sampleService.delete(sample.id);
            }
            repository.deleteById(id);
        }
    }
}

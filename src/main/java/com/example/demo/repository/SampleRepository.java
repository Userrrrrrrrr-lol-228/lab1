package com.example.demo.repository;

import com.example.demo.model.Sample;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class SampleRepository extends InMemoryRepository<Sample> {

    public List<Sample> findByCustomerId(Long customerId) {
        List<Sample> samples = new ArrayList<>();
        for (Sample sample : findAll()) {
            if (customerId.equals(sample.customerId)) {
                samples.add(sample);
            }
        }
        return samples;
    }
}

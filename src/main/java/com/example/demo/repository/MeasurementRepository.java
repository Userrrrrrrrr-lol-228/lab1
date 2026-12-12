package com.example.demo.repository;

import com.example.demo.model.Measurement;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MeasurementRepository extends InMemoryRepository<Measurement> {

    public List<Measurement> findByAnalysisId(Long analysisId) {
        List<Measurement> measurements = new ArrayList<>();
        for (Measurement measurement : findAll()) {
            if (analysisId.equals(measurement.analysisId)) {
                measurements.add(measurement);
            }
        }
        return measurements;
    }
}

package com.example.demo.repository;

import com.example.demo.model.Analysis;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AnalysisRepository extends InMemoryRepository<Analysis> {

    public List<Analysis> findBySampleId(Long sampleId) {
        List<Analysis> analyses = new ArrayList<>();
        for (Analysis analysis : findAll()) {
            if (sampleId.equals(analysis.sampleId)) {
                analyses.add(analysis);
            }
        }
        return analyses;
    }

    public List<Analysis> findByMethodId(Long methodId) {
        List<Analysis> analyses = new ArrayList<>();
        for (Analysis analysis : findAll()) {
            if (methodId.equals(analysis.methodId)) {
                analyses.add(analysis);
            }
        }
        return analyses;
    }
}

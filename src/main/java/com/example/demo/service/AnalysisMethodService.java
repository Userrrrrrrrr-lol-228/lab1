package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.AnalysisMethod;
import com.example.demo.repository.AnalysisMethodRepository;
import com.example.demo.repository.AnalysisRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalysisMethodService extends BaseService<AnalysisMethod> {

    private final AnalysisRepository analysisRepository;
    private final AnalysisService analysisService;

    public AnalysisMethodService(AnalysisMethodRepository repository,
                                 AnalysisRepository analysisRepository,
                                 AnalysisService analysisService) {
        super(repository);
        this.analysisRepository = analysisRepository;
        this.analysisService = analysisService;
    }

    public AnalysisMethod create(AnalysisMethod data) {
        synchronized (DATA_LOCK) {
            data.id = null;
            return repository.save(data);
        }
    }

    public AnalysisMethod update(Long id, AnalysisMethod data) {
        synchronized (DATA_LOCK) {
            AnalysisMethod current = getById(id);
            data.id = id;
            if (data.name == null) {
                data.name = current.name;
            }
            if (data.allowedMaterial == null) {
                data.allowedMaterial = current.allowedMaterial;
            }
            if (data.minValue == null) {
                data.minValue = current.minValue;
            }
            if (data.maxValue == null) {
                data.maxValue = current.maxValue;
            }
            if (data.maxSpread == null) {
                data.maxSpread = current.maxSpread;
            }
            return repository.save(data);
        }
    }

    public void delete(Long id) {
        synchronized (DATA_LOCK) {
            getById(id);
            for (Analysis analysis : analysisRepository.findByMethodId(id)) {
                analysisService.delete(analysis.id);
            }
            repository.deleteById(id);
        }
    }
}

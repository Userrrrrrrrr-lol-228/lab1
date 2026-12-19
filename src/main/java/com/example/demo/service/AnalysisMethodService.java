package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.AnalysisMethod;
import com.example.demo.repository.AnalysisMethodRepository;
import com.example.demo.repository.AnalysisRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalysisMethodService extends BaseService<AnalysisMethod> {

    private final AnalysisRepository analysisRepository;

    public AnalysisMethodService(AnalysisMethodRepository repository, AnalysisRepository analysisRepository) {
        super(repository);
        this.analysisRepository = analysisRepository;
    }

    public AnalysisMethod create(AnalysisMethod data) {
        validate(data);
        data.id = null;
        return repository.save(data);
    }

    public AnalysisMethod update(Long id, AnalysisMethod data) {
        AnalysisMethod current = getById(id);
        requireState(!analysisRepository.existsByMethodIdAndStatusNot(id, Analysis.Status.DRAFT),
                "Методику можно менять, пока все её анализы в черновике");
        if (data.name != null) {
            current.name = data.name;
        }
        if (data.allowedMaterial != null) {
            current.allowedMaterial = data.allowedMaterial;
        }
        if (data.minValue != null) {
            current.minValue = data.minValue;
        }
        if (data.maxValue != null) {
            current.maxValue = data.maxValue;
        }
        if (data.maxSpread != null) {
            current.maxSpread = data.maxSpread;
        }
        validate(current);
        return current;
    }

    @Override
    public void delete(Long id) {
        AnalysisMethod method = getById(id);
        requireState(!analysisRepository.existsByMethodId(id), "Методика используется в анализах");
        repository.delete(method);
    }

    private void validate(AnalysisMethod data) {
        validateText(data.name, "name");
        validateText(data.allowedMaterial, "allowedMaterial");
        validateNumber(data.minValue, "minValue");
        validateNumber(data.maxValue, "maxValue");
        validateNumber(data.maxSpread, "maxSpread");
        if (data.minValue > data.maxValue || data.maxSpread < 0) {
            throw new IllegalArgumentException("minValue должно быть не больше maxValue, а maxSpread — не меньше нуля");
        }
    }
}

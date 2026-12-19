package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.Measurement;
import com.example.demo.repository.MeasurementRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MeasurementService extends BaseService<Measurement> {

    private final AnalysisService analysisService;

    public MeasurementService(MeasurementRepository repository, AnalysisService analysisService) {
        super(repository);
        this.analysisService = analysisService;
    }

    public Measurement create(Measurement data) {
        analysisService.checkMeasurementEditable(data.analysisId);
        validateNumber(data.value, "value");
        requireState(!Boolean.TRUE.equals(data.confirmed), "Новое измерение требует подтверждения");
        data.id = null;
        data.confirmed = false;
        data.time = LocalDateTime.now();
        return repository.save(data);
    }

    public Measurement update(Long id, Measurement data) {
        Measurement current = getById(id);
        requireState(!current.confirmed, "Подтверждённое измерение нельзя менять");
        requireState(!Boolean.TRUE.equals(data.confirmed), "Используйте операцию подтверждения");
        analysisService.checkMeasurementEditable(current.analysisId);
        if (data.analysisId != null) {
            analysisService.checkMeasurementEditable(data.analysisId);
            current.analysisId = data.analysisId;
        }
        if (data.value != null) {
            validateNumber(data.value, "value");
            current.value = data.value;
        }
        return current;
    }

    @Override
    public void delete(Long id) {
        Measurement measurement = getById(id);
        requireState(!measurement.confirmed, "Подтверждённое измерение нельзя удалить");
        analysisService.checkMeasurementEditable(measurement.analysisId);
        repository.delete(measurement);
    }

    public Measurement confirm(Long id) {
        Measurement measurement = getById(id);
        Analysis analysis = analysisService.getById(measurement.analysisId);
        requireState(analysis.status == Analysis.Status.IN_PROGRESS, "Анализ должен быть в работе");
        requireState(!measurement.confirmed, "Измерение уже подтверждено");

        measurement.confirmed = true;
        analysisService.recalculateAverage(analysis);
        return measurement;
    }
}

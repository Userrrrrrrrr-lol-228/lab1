package com.example.demo.service;

import com.example.demo.model.Measurement;
import com.example.demo.repository.AnalysisRepository;
import com.example.demo.repository.MeasurementRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MeasurementService extends BaseService<Measurement> {

    private final AnalysisRepository analysisRepository;
    private final AnalysisService analysisService;

    public MeasurementService(MeasurementRepository repository,
                              AnalysisRepository analysisRepository,
                              AnalysisService analysisService) {
        super(repository);
        this.analysisRepository = analysisRepository;
        this.analysisService = analysisService;
    }

    public Measurement create(Measurement data) {
        synchronized (DATA_LOCK) {
            checkReference(analysisRepository, data.analysisId, "analysisId");
            data.id = null;
            data.time = LocalDateTime.now();
            if (data.confirmed == null) {
                data.confirmed = false;
            }
            Measurement saved = repository.save(data);
            analysisService.recalculateAverage(saved.analysisId);
            return saved;
        }
    }

    public Measurement update(Long id, Measurement data) {
        synchronized (DATA_LOCK) {
            Measurement current = getById(id);
            if (data.analysisId == null) {
                data.analysisId = current.analysisId;
            }
            checkReference(analysisRepository, data.analysisId, "analysisId");

            data.id = id;
            data.time = current.time;
            if (data.value == null) {
                data.value = current.value;
            }
            if (data.confirmed == null) {
                data.confirmed = current.confirmed;
            }

            Measurement saved = repository.save(data);
            if (!saved.analysisId.equals(current.analysisId)) {
                analysisService.recalculateAverage(current.analysisId);
            }
            analysisService.recalculateAverage(saved.analysisId);
            return saved;
        }
    }

    public void delete(Long id) {
        synchronized (DATA_LOCK) {
            Measurement measurement = getById(id);
            repository.deleteById(id);
            analysisService.recalculateAverage(measurement.analysisId);
        }
    }
}

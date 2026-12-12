package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.Measurement;
import com.example.demo.repository.AnalysisMethodRepository;
import com.example.demo.repository.AnalysisRepository;
import com.example.demo.repository.MeasurementRepository;
import com.example.demo.repository.SampleRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService extends BaseService<Analysis> {

    private final SampleRepository sampleRepository;
    private final AnalysisMethodRepository methodRepository;
    private final MeasurementRepository measurementRepository;

    public AnalysisService(AnalysisRepository repository,
                           SampleRepository sampleRepository,
                           AnalysisMethodRepository methodRepository,
                           MeasurementRepository measurementRepository) {
        super(repository);
        this.sampleRepository = sampleRepository;
        this.methodRepository = methodRepository;
        this.measurementRepository = measurementRepository;
    }

    public Analysis create(Analysis data) {
        synchronized (DATA_LOCK) {
            checkReference(sampleRepository, data.sampleId, "sampleId");
            checkReference(methodRepository, data.methodId, "methodId");
            data.id = null;
            data.averageValue = null;
            return repository.save(data);
        }
    }

    public Analysis update(Long id, Analysis data) {
        synchronized (DATA_LOCK) {
            Analysis current = getById(id);
            if (data.sampleId == null) {
                data.sampleId = current.sampleId;
            }
            if (data.methodId == null) {
                data.methodId = current.methodId;
            }
            checkReference(sampleRepository, data.sampleId, "sampleId");
            checkReference(methodRepository, data.methodId, "methodId");

            data.id = id;
            data.averageValue = current.averageValue;
            if (data.status == null) {
                data.status = current.status;
            }
            return repository.save(data);
        }
    }

    public void delete(Long id) {
        synchronized (DATA_LOCK) {
            getById(id);
            for (Measurement measurement : measurementRepository.findByAnalysisId(id)) {
                measurementRepository.deleteById(measurement.id);
            }
            repository.deleteById(id);
        }
    }

    void recalculateAverage(Long id) {
        synchronized (DATA_LOCK) {
            Analysis current = repository.findById(id);
            if (current == null) {
                return;
            }

            double sum = 0;
            int count = 0;
            for (Measurement measurement : measurementRepository.findByAnalysisId(id)) {
                if (Boolean.TRUE.equals(measurement.confirmed) && measurement.value != null) {
                    sum += measurement.value;
                    count++;
                }
            }

            Analysis updated = new Analysis();
            updated.id = current.id;
            updated.sampleId = current.sampleId;
            updated.methodId = current.methodId;
            updated.status = current.status;
            updated.averageValue = count == 0 ? null : sum / count;
            repository.save(updated);
        }
    }
}

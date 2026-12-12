package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.Sample;
import com.example.demo.repository.AnalysisRepository;
import com.example.demo.repository.SampleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class SampleService extends BaseService<Sample> {

    private final UserRepository userRepository;
    private final AnalysisRepository analysisRepository;
    private final AnalysisService analysisService;

    public SampleService(SampleRepository repository,
                         UserRepository userRepository,
                         AnalysisRepository analysisRepository,
                         AnalysisService analysisService) {
        super(repository);
        this.userRepository = userRepository;
        this.analysisRepository = analysisRepository;
        this.analysisService = analysisService;
    }

    public Sample create(Sample data) {
        synchronized (DATA_LOCK) {
            checkReference(userRepository, data.customerId, "customerId");
            data.id = null;
            data.receivedDate = LocalDate.now();
            return repository.save(data);
        }
    }

    public Sample update(Long id, Sample data) {
        synchronized (DATA_LOCK) {
            Sample current = getById(id);
            if (data.customerId == null) {
                data.customerId = current.customerId;
            }
            checkReference(userRepository, data.customerId, "customerId");

            data.id = id;
            data.receivedDate = current.receivedDate;
            if (data.material == null) {
                data.material = current.material;
            }
            if (data.status == null) {
                data.status = current.status;
            }
            return repository.save(data);
        }
    }

    public void delete(Long id) {
        synchronized (DATA_LOCK) {
            getById(id);
            for (Analysis analysis : analysisRepository.findBySampleId(id)) {
                analysisService.delete(analysis.id);
            }
            repository.deleteById(id);
        }
    }
}

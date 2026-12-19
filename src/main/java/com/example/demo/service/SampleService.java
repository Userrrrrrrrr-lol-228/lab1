package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.Sample;
import com.example.demo.repository.AnalysisRepository;
import com.example.demo.repository.SampleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SampleService extends BaseService<Sample> {

    private final UserRepository userRepository;
    private final AnalysisRepository analysisRepository;

    public SampleService(SampleRepository repository,
                         UserRepository userRepository,
                         AnalysisRepository analysisRepository) {
        super(repository);
        this.userRepository = userRepository;
        this.analysisRepository = analysisRepository;
    }

    public Sample create(Sample data) {
        related(userRepository, data.customerId, "customerId");
        requireState(data.status == null || data.status == Sample.Status.RECEIVED,
                "Новый образец получает статус RECEIVED");
        if (data.material == null) {
            data.material = "Metal";
        }
        validateText(data.material, "material");
        data.id = null;
        data.status = Sample.Status.RECEIVED;
        data.receivedDate = LocalDate.now();
        return repository.save(data);
    }

    public Sample update(Long id, Sample data) {
        Sample current = getById(id);
        requireOpen(current);
        requireState(data.status == null || data.status == current.status,
                "Статус образца меняется бизнес-операциями");
        if (data.material != null && !data.material.equals(current.material)) {
            requireState(current.status == Sample.Status.RECEIVED,
                    "Материал можно менять до начала анализов");
            validateText(data.material, "material");
            current.material = data.material;
        }
        if (data.customerId != null) {
            related(userRepository, data.customerId, "customerId");
            current.customerId = data.customerId;
        }
        return current;
    }

    public Sample close(Long id) {
        Sample sample = getById(id);
        requireOpen(sample);
        List<Analysis> analyses = analysisRepository.findBySampleId(id);
        boolean hasPassed = false;
        boolean hasFailed = false;
        for (Analysis analysis : analyses) {
            requireState(analysis.status != Analysis.Status.DRAFT && analysis.status != Analysis.Status.IN_PROGRESS,
                    "У образца есть незавершённые анализы");
            hasPassed |= analysis.status == Analysis.Status.PASSED;
            hasFailed |= analysis.status == Analysis.Status.FAILED;
        }
        requireState(hasPassed || hasFailed, "Для закрытия образца нужен результат хотя бы одного анализа");
        sample.status = hasFailed ? Sample.Status.REJECTED : Sample.Status.ACCEPTED;
        return sample;
    }

    Sample openSample(Long id) {
        Sample sample = related(repository, id, "sampleId");
        requireOpen(sample);
        return sample;
    }

    private void requireOpen(Sample sample) {
        requireState(sample.status == Sample.Status.RECEIVED || sample.status == Sample.Status.IN_PROGRESS,
                "Образец уже закрыт");
    }
}

package com.example.demo.service;

import com.example.demo.model.Analysis;
import com.example.demo.model.AnalysisMethod;
import com.example.demo.model.Measurement;
import com.example.demo.model.Sample;
import com.example.demo.repository.AnalysisMethodRepository;
import com.example.demo.repository.AnalysisRepository;
import com.example.demo.repository.MeasurementRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
public class AnalysisService extends BaseService<Analysis> {

    private final SampleService sampleService;
    private final AnalysisMethodRepository methodRepository;
    private final MeasurementRepository measurementRepository;

    public AnalysisService(AnalysisRepository repository,
                           SampleService sampleService,
                           AnalysisMethodRepository methodRepository,
                           MeasurementRepository measurementRepository) {
        super(repository);
        this.sampleService = sampleService;
        this.methodRepository = methodRepository;
        this.measurementRepository = measurementRepository;
    }

    public Analysis create(Analysis data) {
        sampleService.openSample(data.sampleId);
        related(methodRepository, data.methodId, "methodId");
        requireState(data.status == null || data.status == Analysis.Status.DRAFT,
                "Новый анализ получает статус DRAFT");
        data.id = null;
        data.status = Analysis.Status.DRAFT;
        data.averageValue = null;
        return repository.save(data);
    }

    public Analysis update(Long id, Analysis data) {
        Analysis current = getById(id);
        requireState(current.status == Analysis.Status.DRAFT, "Редактировать можно только черновик анализа");
        requireState(data.status == null || data.status == current.status,
                "Статус анализа меняется бизнес-операциями");
        if (data.sampleId != null) {
            sampleService.openSample(data.sampleId);
            current.sampleId = data.sampleId;
        }
        if (data.methodId != null) {
            related(methodRepository, data.methodId, "methodId");
            current.methodId = data.methodId;
        }
        return current;
    }

    @Override
    public void delete(Long id) {
        Analysis analysis = getById(id);
        sampleService.openSample(analysis.sampleId);
        requireState(analysis.status == Analysis.Status.DRAFT || analysis.status == Analysis.Status.CANCELLED,
                "Удалить можно только черновик или отменённый анализ");
        repository.delete(analysis);
    }

    public Analysis start(Long id) {
        Analysis analysis = getById(id);
        requireState(analysis.status == Analysis.Status.DRAFT, "Запустить можно только черновик анализа");
        Sample sample = sampleService.openSample(analysis.sampleId);
        AnalysisMethod method = related(methodRepository, analysis.methodId, "methodId");
        requireState(method.allowedMaterial.equalsIgnoreCase(sample.material),
                "Методика не подходит для материала образца");

        analysis.status = Analysis.Status.IN_PROGRESS;
        sample.status = Sample.Status.IN_PROGRESS;
        return analysis;
    }

    public Analysis cancel(Long id) {
        Analysis analysis = getById(id);
        requireState(analysis.status == Analysis.Status.DRAFT || analysis.status == Analysis.Status.IN_PROGRESS,
                "Отменить можно только черновик или анализ в работе");
        requireState(measurementRepository.findByAnalysisIdAndConfirmedTrue(id).isEmpty(),
                "В анализе уже есть подтверждённые измерения");

        analysis.status = Analysis.Status.CANCELLED;
        return analysis;
    }

    public Analysis finish(Long id) {
        Analysis analysis = getById(id);
        requireState(analysis.status == Analysis.Status.IN_PROGRESS, "Анализ должен быть в работе");
        List<Measurement> confirmed = measurementRepository.findByAnalysisIdAndConfirmedTrue(id);
        requireState(confirmed.size() >= 2, "Нужны хотя бы два подтверждённых измерения");

        DoubleSummaryStatistics statistics = confirmed.stream()
                .mapToDouble(measurement -> measurement.value)
                .summaryStatistics();
        AnalysisMethod method = related(methodRepository, analysis.methodId, "methodId");
        boolean passed = analysis.averageValue >= method.minValue
                && analysis.averageValue <= method.maxValue
                && statistics.getMax() - statistics.getMin() <= method.maxSpread;
        analysis.status = passed ? Analysis.Status.PASSED : Analysis.Status.FAILED;
        return analysis;
    }

    void checkMeasurementEditable(Long id) {
        Analysis analysis = related(repository, id, "analysisId");
        requireState(analysis.status == Analysis.Status.DRAFT || analysis.status == Analysis.Status.IN_PROGRESS,
                "Редактировать измерения можно в черновике или анализе в работе");
    }

    void recalculateAverage(Analysis analysis) {
        List<Measurement> confirmed = measurementRepository.findByAnalysisIdAndConfirmedTrue(analysis.id);
        BigDecimal sum = BigDecimal.ZERO;
        for (Measurement measurement : confirmed) {
            sum = sum.add(BigDecimal.valueOf(measurement.value));
        }
        analysis.averageValue = sum.divide(BigDecimal.valueOf(confirmed.size()), MathContext.DECIMAL128).doubleValue();
    }
}

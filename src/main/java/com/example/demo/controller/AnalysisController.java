package com.example.demo.controller;

import com.example.demo.model.Analysis;
import com.example.demo.service.AnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @GetMapping
    public List<Analysis> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Analysis getOne(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Analysis create(@RequestBody Analysis data) {
        return service.create(data);
    }

    @PatchMapping("/{id}")
    public Analysis update(@PathVariable Long id, @RequestBody Analysis data) {
        return service.update(id, data);
    }

    @PostMapping("/{id}/start")
    public Analysis start(@PathVariable Long id) {
        return service.start(id);
    }

    @PostMapping("/{id}/cancel")
    public Analysis cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/finish")
    public Analysis finish(@PathVariable Long id) {
        return service.finish(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

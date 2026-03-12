package com.labour.service.controller;

import com.labour.service.dto.WorkerAssignRequestDto;
import com.labour.service.dto.WorkerCreateUpdateRequestDto;
import com.labour.service.dto.WorkerResponseDto;
import com.labour.service.service.WorkerService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
public class WorkerController {

    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @PostMapping
   
    public ResponseEntity<WorkerResponseDto> create(@Valid @RequestBody WorkerCreateUpdateRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workerService.createWorker(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkerResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(workerService.getWorker(id));
    }

    @GetMapping
    public ResponseEntity<List<WorkerResponseDto>> getAll() {
        return ResponseEntity.ok(workerService.getAllWorkers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkerResponseDto> update(@PathVariable Long id, @Valid @RequestBody WorkerCreateUpdateRequestDto dto) {
        return ResponseEntity.ok(workerService.updateWorker(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workerService.deleteWorker(id);
        return ResponseEntity.noContent().build();
    }

    // NEW: Assign to project
    @PostMapping("/assign")
    public ResponseEntity<WorkerResponseDto> assignToProject(@Valid @RequestBody WorkerAssignRequestDto dto) {
        return ResponseEntity.ok(workerService.assignWorkerToProject(dto));
    }
    


}

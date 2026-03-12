package com.labour.service.controller;

import com.labour.service.dto.LabourTypeRequestDto;
import com.labour.service.dto.LabourTypeResponseDto;
import com.labour.service.service.LabourTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labour-types")
public class LabourTypeController {

    private final LabourTypeService labourTypeService;

    public LabourTypeController(LabourTypeService labourTypeService) {
        this.labourTypeService = labourTypeService;
    }

    @PostMapping
    public ResponseEntity<LabourTypeResponseDto> create(@Valid @RequestBody LabourTypeRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(labourTypeService.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<LabourTypeResponseDto>> getAll() {
        return ResponseEntity.ok(labourTypeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LabourTypeResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(labourTypeService.getById(id));
    }

    // NEW: Update default salary
    @PutMapping("/{id}")
    public ResponseEntity<LabourTypeResponseDto> update(@PathVariable Long id, @Valid @RequestBody LabourTypeRequestDto dto) {
        LabourTypeResponseDto updated = labourTypeService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    // NEW: Delete (optional)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        labourTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

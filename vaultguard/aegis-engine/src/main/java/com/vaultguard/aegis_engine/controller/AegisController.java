package com.vaultguard.aegis_engine.controller;

import com.vaultguard.aegis_engine.dto.ScanRequest;
import com.vaultguard.aegis_engine.dto.ScanResponse;
import com.vaultguard.aegis_engine.model.CodeScanEvent;
import com.vaultguard.aegis_engine.respository.CodeScanRepository;
import com.vaultguard.aegis_engine.service.AegisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aegis")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AegisController {

    private final AegisService aegisService;
    private final CodeScanRepository codeScanRepository;

    // Code scan karo
    @PostMapping("/scan")
    public ResponseEntity<ScanResponse> scanCode(
            @RequestBody ScanRequest request) {
        log.info("Scan request from developer: {}",
                request.getDeveloperId());
        ScanResponse response = aegisService.scanCode(request);
        return ResponseEntity.ok(response);
    }

    // Saare scan events fetch karo
    @GetMapping("/scans")
    public ResponseEntity<List<CodeScanEvent>> getAllScans() {
        return ResponseEntity.ok(codeScanRepository.findAll());
    }

    // Sirf blocked scans fetch karo
    @GetMapping("/scans/blocked")
    public ResponseEntity<List<CodeScanEvent>> getBlockedScans() {
        return ResponseEntity.ok(
                codeScanRepository.findByResult("BLOCKED"));
    }

    // Developer ke scans fetch karo
    @GetMapping("/scans/developer/{developerId}")
    public ResponseEntity<List<CodeScanEvent>> getByDeveloper(
            @PathVariable String developerId) {
        return ResponseEntity.ok(
                codeScanRepository.findByDeveloperId(developerId));
    }

    // Health check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Aegis Engine is running");
    }
}
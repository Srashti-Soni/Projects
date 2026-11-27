package com.vaultguard.aegis_engine.service;

import com.vaultguard.aegis_engine.dto.ScanRequest;
import com.vaultguard.aegis_engine.dto.ScanResponse;
import com.vaultguard.aegis_engine.kafka.AegisProducer;
import com.vaultguard.aegis_engine.model.CodeScanEvent;
import com.vaultguard.aegis_engine.respository.CodeScanRepository;
import lombok.RequiredArgsConstructor;import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AegisService {

    private final AegisScanner aegisScanner;
    private final CodeScanRepository codeScanRepository;
    private final AegisProducer aegisProducer;

    public ScanResponse scanCode(ScanRequest request) {

        // Scan karo
        AegisScanner.ScanResult scanResult =
                aegisScanner.scan(request.getCode());

        // Scan event banao
        CodeScanEvent event = new CodeScanEvent();
        event.setScanId(UUID.randomUUID().toString());
        event.setDeveloperId(request.getDeveloperId());
        event.setResult(scanResult.result);
        event.setSensitivityType(scanResult.sensitivityType);
        event.setOriginalCode(request.getCode());
        event.setRedactedCode(scanResult.redactedCode);
        event.setAction(scanResult.action);
        event.setRiskScore(scanResult.riskScore);
        event.setScannedAt(LocalDateTime.now());

        // Database mein save karo
        codeScanRepository.save(event);

        // Kafka pe publish karo
        aegisProducer.publishScanEvent(event);

        log.info("Scan complete → Developer: {} | Result: {} | Risk: {}",
                request.getDeveloperId(),
                scanResult.result,
                scanResult.riskScore);

        // Response banao
        ScanResponse response = new ScanResponse();
        response.setScanId(event.getScanId());
        response.setResult(scanResult.result);
        response.setAction(scanResult.action);
        response.setSensitivityType(scanResult.sensitivityType);
        response.setRiskScore(scanResult.riskScore);
        response.setRedactedCode(scanResult.redactedCode);
        response.setDetectedPatterns(scanResult.detectedPatterns);
        response.setMessage(scanResult.action);

        return response;
    }
}
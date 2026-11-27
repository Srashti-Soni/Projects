package com.vaultguard.aegis_engine.kafka;

import com.vaultguard.aegis_engine.model.CodeScanEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AegisProducer {

    private final KafkaTemplate<String, CodeScanEvent> kafkaTemplate;

    public void publishScanEvent(CodeScanEvent event) {
        log.info("Publishing scan event to Kafka: {}", event.getScanId());
        kafkaTemplate.send("code-audit-events",
                event.getScanId(),
                event);
        log.info("Scan event published → Result: {} | Developer: {}",
                event.getResult(),
                event.getDeveloperId());
    }
}
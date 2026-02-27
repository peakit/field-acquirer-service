package com.forms.field.acquirer.controller;

import com.forms.field.acquirer.dto.FieldAcquisitionRequest;
import com.forms.field.acquirer.dto.FieldAcquisitionResponse;
import com.forms.field.acquirer.service.FieldAcquirerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Field Acquisition operations
 */
@Slf4j
@RestController
@RequestMapping("/acquire")
public class FieldAcquirerController {

    private final FieldAcquirerService fieldAcquirerService;

    public FieldAcquirerController(FieldAcquirerService fieldAcquirerService) {
        this.fieldAcquirerService = fieldAcquirerService;
    }

    /**
     * Acquire fields with name, resKey, domain, and resource identifiers (customerId, policyId, claimId, etc.)
     */
    @PostMapping("/fields")
    public ResponseEntity<FieldAcquisitionResponse> acquireFields(@RequestBody FieldAcquisitionRequest request) {
        log.info("POST request to acquire {} fields", request.getFields() != null ? request.getFields().size() : 0);

        try {
            if (request.getFields() == null || request.getFields().isEmpty()) {
                log.warn("Empty fields provided");
                return ResponseEntity.badRequest()
                        .body(FieldAcquisitionResponse.builder()
                                .success(false)
                                .message("Fields cannot be empty")
                                .build());
            }

            FieldAcquisitionResponse response = fieldAcquirerService.acquireFields(
                    request.getFields(), 
                    request.getResourceIdentifiers()
            );
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error acquiring fields", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(FieldAcquisitionResponse.builder()
                            .success(false)
                            .message("Error acquiring fields: " + e.getMessage())
                            .build());
        }
    }

}

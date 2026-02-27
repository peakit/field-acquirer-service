package com.forms.field.acquirer.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.forms.field.acquirer.dto.DomainFieldResolutionRequest;
import com.forms.field.acquirer.dto.DomainFieldResolutionResponse;
import com.forms.field.acquirer.dto.FieldAcquisitionResponse;
import com.forms.field.acquirer.dto.FieldInfo;
import com.forms.field.acquirer.dto.FieldRequest;
import com.forms.field.acquirer.dto.ResourceIdentifiers;
import com.forms.field.acquirer.dto.ResolvedField;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of FieldAcquirerService
 */
@Slf4j
@Service
public class FieldAcquirerServiceImpl implements FieldAcquirerService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${source.abstraction.service.url}")
    private String sourceAbstractionUrl;

    @Value("${source.abstraction.service.api.base-path}")
    private String sourceAbstractionBasePath;

    public FieldAcquirerServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public FieldAcquisitionResponse acquireFields(List<FieldInfo> fields) {
        return acquireFields(fields, null);
    }

    @Override
    public FieldAcquisitionResponse acquireFields(List<FieldInfo> fields, ResourceIdentifiers resourceIdentifiers) {
        int fieldCount = fields != null ? fields.size() : 0;
        log.info("Acquiring {} fields", fieldCount);

        try {
            if (fields == null || fields.isEmpty()) {
                log.warn("No fields provided");
                return FieldAcquisitionResponse.builder()
                        .success(false)
                        .message("Fields cannot be empty")
                        .build();
            }

            // Step 1: Group fields by domain
            Map<String, List<FieldInfo>> fieldsByDomain = groupFieldsByDomain(fields);

            // Step 2: Resolve fields for each domain
            List<ResolvedField> resolvedFields = new ArrayList<>();
            for (Map.Entry<String, List<FieldInfo>> entry : fieldsByDomain.entrySet()) {
                String domain = entry.getKey();
                List<FieldInfo> fieldsInDomain = entry.getValue();

                log.debug("Resolving {} fields for domain: {}", fieldsInDomain.size(), domain);

                List<ResolvedField> resolvedForDomain = resolveFieldsForDomain(domain, fieldsInDomain, resourceIdentifiers);
                resolvedFields.addAll(resolvedForDomain);
            }

            return FieldAcquisitionResponse.builder()
                    .success(true)
                    .message(String.format("Field acquisition completed for %d fields", fieldCount))
                    .resolvedFields(resolvedFields)
                    .build();

        } catch (Exception e) {
            log.error("Error acquiring fields", e);
            return FieldAcquisitionResponse.builder()
                    .success(false)
                    .message("Error acquiring fields: " + e.getMessage())
                    .build();
        }
    }

    private Map<String, List<FieldInfo>> groupFieldsByDomain(List<FieldInfo> fields) {
        log.debug("Grouping fields by domain");

        Map<String, List<FieldInfo>> fieldsByDomain = new HashMap<>();

        if (fields != null) {
            for (FieldInfo fieldInfo : fields) {
                String domain = fieldInfo.getDataDomain();
                if (domain != null) {
                    fieldsByDomain.computeIfAbsent(domain, k -> new ArrayList<>()).add(fieldInfo);
                }
            }
        }

        log.debug("Grouped fields into {} domains", fieldsByDomain.size());
        return fieldsByDomain;
    }

    private List<ResolvedField> resolveFieldsForDomain(String domain, List<FieldInfo> fieldInfos, ResourceIdentifiers resourceIdentifiers) {
        log.debug("Resolving fields for domain: {}", domain);

        try {
            // Convert FieldInfo to FieldRequest with additionalParams
            List<FieldRequest> fieldRequests = fieldInfos.stream()
                    .map(fi -> {
                        Map<String, String> additionalParams = new HashMap<>();
                        
                        // Get the appropriate identifier for this domain
                        if (resourceIdentifiers != null) {
                            String identifier = resourceIdentifiers.getIdentifier(domain);
                            if (identifier != null) {
                                String domainLower = domain.toLowerCase();
                                String identifierKey = domainLower + "Id";  // e.g., "customerId", "policyId", "claimId"
                                additionalParams.put(identifierKey, identifier);
                                log.debug("Adding {} for domain: {} with value: {}", identifierKey, domain, identifier);
                            }
                        }
                        
                        return FieldRequest.builder()
                                .name(fi.getName())
                                .resKey(fi.getResKey())
                                .additionalParams(additionalParams)
                                .build();
                    })
                    .collect(Collectors.toList());

            // Create resolution request
            DomainFieldResolutionRequest resolutionRequest = DomainFieldResolutionRequest.builder()
                    .domain(domain)
                    .fields(fieldRequests)
                    .build();

            // Call source abstraction service
            String url = sourceAbstractionUrl + sourceAbstractionBasePath;
            log.debug("Calling source abstraction URL: {}", url);

            String response = restTemplate.postForObject(url, resolutionRequest, String.class);

            if (response == null) {
                log.warn("Empty response from source abstraction service");
                return List.of();
            }

            JsonNode rootNode = objectMapper.readTree(response);
            DomainFieldResolutionResponse resolutionResponse = objectMapper.treeToValue(rootNode, DomainFieldResolutionResponse.class);

            return resolutionResponse.getResolvedFields() != null ? resolutionResponse.getResolvedFields() : List.of();

        } catch (Exception e) {
            log.error("Error resolving fields for domain: {}", domain, e);
            throw new RuntimeException("Error resolving fields for domain: " + domain, e);
        }
    }

}

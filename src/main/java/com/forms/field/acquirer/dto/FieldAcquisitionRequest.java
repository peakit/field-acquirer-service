package com.forms.field.acquirer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for field acquisition request
 * Accepts a list of fields with name, resKey, and domain to acquire
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldAcquisitionRequest {

    private List<FieldInfo> fields;
    private ResourceIdentifiers resourceIdentifiers;  // Encapsulates all resource IDs (customerId, policyId, claimId, etc.)
}


package com.forms.field.acquirer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for field acquisition response
 * Returns just resolved fields without form mapping
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldAcquisitionResponse {

    private boolean success;
    private String message;
    private List<ResolvedField> resolvedFields;

}

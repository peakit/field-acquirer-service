package com.forms.field.acquirer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for field planning response (from field planner service)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldPlanningResponse {

    private boolean success;
    private String message;
    private Map<String, FormFieldPlan> formFieldPlans;

}

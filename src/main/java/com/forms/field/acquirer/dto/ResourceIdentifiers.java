package com.forms.field.acquirer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Encapsulates all resource identifiers in a map using convention: <domain>Id
 * 
 * Convention:
 * - For customer domain: use customerId
 * - For policy domain: use policyId
 * - For claim domain: use claimId
 * - For any new domain: use <domain>Id as the key
 * 
 * If domain-specific identifier not found, defaults to customerId
 * This allows extensibility without code changes as new resolvers onboard with their own identifiers.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceIdentifiers {
    
    // Store all identifiers in a map: key patterns like "customerId", "policyId", "claimId", etc.
    private Map<String, String> identifiers;
    
    /**
     * Get an identifier for a domain following convention: <domain>Id
     * Example: for domain "customer", looks for key "customerId"
     * Falls back to customerId if domain-specific ID not found
     */
    public String getIdentifier(String domain) {
        if (domain == null || identifiers == null || identifiers.isEmpty()) {
            return null;
        }
        
        String domainLower = domain.toLowerCase();
        
        // Try domain-specific key using convention: <domain>Id
        // E.g., for "customer" domain -> "customerId", for "policy" -> "policyId", for "claim" -> "claimId"
        String domainSpecificKey = domainLower + "Id";
        String identifier = identifiers.get(domainSpecificKey);
        
        if (identifier != null) {
            return identifier;
        }
        
        // Fallback to customerId for unknown/new domains
        return identifiers.get("customerId");
    }
    
    /**
     * Add an identifier to the map
     */
    public void addIdentifier(String key, String value) {
        if (this.identifiers == null) {
            this.identifiers = new HashMap<>();
        }
        this.identifiers.put(key, value);
    }
}


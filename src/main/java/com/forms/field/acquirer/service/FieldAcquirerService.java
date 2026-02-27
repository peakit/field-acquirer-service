package com.forms.field.acquirer.service;

import java.util.List;

import com.forms.field.acquirer.dto.FieldAcquisitionResponse;
import com.forms.field.acquirer.dto.FieldInfo;
import com.forms.field.acquirer.dto.ResourceIdentifiers;

/**
 * Service interface for field acquisition
 */
public interface FieldAcquirerService {

    /**
     * Acquire specific fields with name, resKey, and domain
     */
    FieldAcquisitionResponse acquireFields(List<FieldInfo> fields);

    /**
     * Acquire specific fields with name, resKey, domain, and resource identifiers
     * The resourceIdentifiers encapsulate customerId, policyId, claimId, and extensible for future identifiers
     */
    FieldAcquisitionResponse acquireFields(List<FieldInfo> fields, ResourceIdentifiers resourceIdentifiers);
    
}

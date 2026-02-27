# Field Acquirer Service

A Spring Boot 3.5 microservice that acquires field values for forms by:
1. Taking field plans from Field Planner Service (as input)
2. Grouping fields by domain
3. Calling Source Abstraction Layer Service for each domain
4. Aggregating resolved field values by form

## Overview

The Field Acquirer Service consumes field plans (response from Field Planner Service) and resolves actual field values from domain-specific sources through the Source Abstraction Layer Service.

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.5.0
- **Maven**: Build tool
- **Jackson**: JSON/XML processing
- **Lombok**: Code generation

## Building

```bash
mvn clean package
```

## Running

```bash
mvn spring-boot:run
```

The service will start on port 8084 by default.

## Configuration

Update `src/main/resources/application.yml` to configure:

- `source.abstraction.service.url`: URL of the Source Abstraction Layer service
- `source.abstraction.service.api.base-path`: Base path for SAL APIs
- `server.port`: Server port (default: 8084)

## API Endpoints

### Acquire Fields for Form Plans
```
POST /acquire/fields
```

Request body (accepts response from field-planner-service):
```json
{
  "formFieldPlans": {
    "OperatorRestrictionEndorsementForm": {
      "formName": "OperatorRestrictionEndorsementForm",
      "formDescription": "Operator Restriction Endorsement",
      "fieldsToGet": [
        {
          "name": "Policy.Number",
          "resKey": "DEF",
          "dataDomain": "policy*.",
          "description": "Policy Number"
        },
        {
          "name": "NamedInsured1.FirstName",
          "resKey": "ABC",
          "dataDomain": "customer*.",
          "description": "Policy Holder First Name"
        }
      ]
    },
    "PropertyPolicyForm": {
      "formName": "PropertyPolicyForm",
      "formDescription": "Property Policy Form",
      "fieldsToGet": [...]
    }
  }
}
```

Response:
```json
{
  "success": true,
  "message": "Field acquisition completed for 2 forms",
  "acquisitionResult": {
    "OperatorRestrictionEndorsementForm": {
      "customer*.": [
        {
          "name": "NamedInsured1.FirstName",
          "resKey": "ABC",
          "value": "John Doe",
          "resolved": true
        }
      ],
      "policy*.": [
        {
          "name": "Policy.Number",
          "resKey": "DEF",
          "value": "POL-2024-001",
          "resolved": true
        }
      ]
    },
    "PropertyPolicyForm": {
      "customer*.": [...],
      "policy*.": [...],
      "property*.": [
        {
          "name": "Property.Address",
          "resKey": "PROP_ADDR",
          "value": "123 Main Street, Springfield, IL 62701",
          "resolved": true
        },
        {
          "name": "Property.Description",
          "resKey": "PROP_DESC",
          "value": "Single Family Home with 2000 sq ft",
          "resolved": true
        }
      ]
    }
  }
}
```

## Service Flow

1. **Input**: Field plans map from field-planner-service
2. **Group by Domain**: Organize fields by dataDomain
3. **Call SAL**: For each domain, call Source Abstraction Layer with grouped fields
4. **Reorganize by Form**: Regroup resolved fields by form
5. **Output**: Map of form names to Map of domains to resolved field lists

## Error Handling

- Invalid requests (empty form field plans) return 400 Bad Request
- Errors during processing return 500 Internal Server Error with error message
- Individual field resolution failures are included in response with `resolved: false`

## Dependencies

- Source Abstraction Layer Service (http://localhost:8083)

## Logging

Logs are configured at different levels:
- Root: INFO
- Application: DEBUG

Detailed logs track:
- Field acquisition progress
- Service calls to SAL
- Domain grouping process
- Field resolution results

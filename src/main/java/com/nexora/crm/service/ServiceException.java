package com.nexora.crm.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Business validation exception used by the service layer.
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;
    private final Map<String, String> fieldErrors;

    public ServiceException(String message) {
        super(message);
        this.fieldErrors = Collections.emptyMap();
    }

    public ServiceException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}


package com.panamamatrix.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents an incoming request to the PanamaMatrix pricing engine.
 *
 * Stores the selected pricing model and its numerical parameters.
 */
public class PricingRequest {

    private final String modelName;
    private final Map<String, Double> parameters;

    public PricingRequest(
            String modelName,
            Map<String, Double> parameters) {

        if (modelName == null || modelName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Model name cannot be empty."
            );
        }

        if (parameters == null) {
            throw new IllegalArgumentException(
                    "Parameters cannot be null."
            );
        }

        this.modelName = modelName;
        this.parameters = Collections.unmodifiableMap(
                new HashMap<>(parameters)
        );
    }

    public String getModelName() {
        return modelName;
    }

    public Map<String, Double> getParameters() {
        return parameters;
    }
}

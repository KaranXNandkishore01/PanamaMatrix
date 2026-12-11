
package com.panamamatrix.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles pricing requests and sends them to the correct pricing model.
 */
public class DefaultPricingEngine implements PricingEngine {

    private final Map<String, PricingModel> pricingModels;

    public DefaultPricingEngine(List<PricingModel> models) {
        if (models == null) {
            throw new IllegalArgumentException(
                    "Pricing models cannot be null."
            );
        }

        this.pricingModels = new HashMap<>();

        for (PricingModel model : models) {
            if (model == null) {
                throw new IllegalArgumentException(
                        "A pricing model cannot be null."
                );
            }

            String name = model.getModelName();

            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Pricing model name cannot be empty."
                );
            }

            if (pricingModels.putIfAbsent(name, model) != null) {
                throw new IllegalArgumentException(
                        "Duplicate pricing model: " + name
                );
            }
        }
    }

    @Override
    public PricingResult execute(PricingRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Pricing request cannot be null."
            );
        }

        PricingModel model =
                pricingModels.get(request.getModelName());

        if (model == null) {
            throw new IllegalArgumentException(
                    "Pricing model not found: "
                            + request.getModelName()
            );
        }

        return model.calculate(request);
    }
}

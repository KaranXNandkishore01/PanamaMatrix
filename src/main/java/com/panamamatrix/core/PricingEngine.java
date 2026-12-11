
package com.panamamatrix.core;

/**
 * Defines the main contract for the PanamaMatrix pricing engine.
 */
public interface PricingEngine {

    /**
     * Processes a pricing request and returns its result.
     *
     * @param request pricing request containing model and parameters
     * @return pricing calculation result
     */
    PricingResult execute(PricingRequest request);
}

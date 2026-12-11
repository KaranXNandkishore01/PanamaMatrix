
package com.panamamatrix.core;

/**
 * Contract for all quantitative pricing models.
 *
 * Each pricing model must implement the calculate method.
 */
public interface PricingModel {

    /**
     * Returns the name identifying this pricing model.
     *
     * @return pricing model name
     */
    String getModelName();

    /**
     * Calculates a price using the supplied request.
     *
     * @param request pricing input parameters
     * @return calculated pricing result
     */
    PricingResult calculate(PricingRequest request);
}

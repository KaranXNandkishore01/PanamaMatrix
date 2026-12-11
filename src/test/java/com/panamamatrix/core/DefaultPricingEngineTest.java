
package com.panamamatrix.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultPricingEngineTest {

    @Test
    void shouldExecuteCorrectPricingModel() {

        PricingModel model = new PricingModel() {

            @Override
            public String getModelName() {
                return "TestModel";
            }

            @Override
            public PricingResult calculate(PricingRequest request) {
                return new PricingResult(
                        "TestModel",
                        150.0,
                        true,
                        "Calculation completed"
                );
            }
        };

        PricingEngine engine =
                new DefaultPricingEngine(List.of(model));

        PricingRequest request = new PricingRequest(
                "TestModel",
                Map.of("value", 100.0)
        );

        PricingResult result = engine.execute(request);

        assertTrue(result.isSuccessful());
        assertEquals(150.0, result.getCalculatedPrice());
        assertEquals("TestModel", result.getModelName());
    }

    @Test
    void shouldRejectUnknownPricingModel() {

        PricingEngine engine =
                new DefaultPricingEngine(List.of());

        PricingRequest request = new PricingRequest(
                "UnknownModel",
                Map.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.execute(request)
        );
    }

    @Test
    void shouldRejectNullRequest() {

        PricingEngine engine =
                new DefaultPricingEngine(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.execute(null)
        );
    }
}

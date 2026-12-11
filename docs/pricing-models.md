# PanamaMatrix - Quantitative Pricing Models

**Issue:** #4 Quantitative Pricing Models
**Branch:** `feature/pricing-models`
**Author:** K Jyothi
**Status:** Draft - pending Team Lead review

---

## 1. Purpose

This document describes the quantitative pricing module of PanamaMatrix. The module contains the mathematical pricing models and plugs into the Core Engine through the `PricingModel` interface.

As defined in `core-engine-design.md`, the Core Engine does not contain model-specific formulas. All pricing mathematics lives in this module.

## 2. Scope

**In scope**

- Pricing of European call and put options
- Three pricing models: Black-Scholes, Binomial tree, Monte Carlo
- Input validation and numerical edge-case handling
- Unit tests with validated sample values

**Out of scope (for now)**

- Off-heap memory handling (Issue #3)
- Engine orchestration (Issue #2)
- Performance benchmarking (Issue #5)

## 3. Pricing Models

| # | Model | Class (planned) | Model name key | Notes |
|---|---|---|---|---|
| 1 | Black-Scholes | `BlackScholesModel` | `BLACK_SCHOLES` | Closed-form price for European options |
| 2 | Binomial tree (CRR) | `BinomialTreeModel` | `BINOMIAL` | Converges to Black-Scholes as steps increase |
| 3 | Monte Carlo (GBM) | `MonteCarloModel` | `MONTE_CARLO` | Simulation-based, seeded for repeatable results |

## 4. Input Parameters

Parameters are passed to the model as a `Map<String, Double>` inside `PricingRequest`.

| Key | Meaning | Unit | Valid range |
|---|---|---|---|
| `spot` | Current price of the underlying asset | currency | > 0 |
| `strike` | Strike price of the option | currency | > 0 |
| `rate` | Risk-free interest rate (0.05 = 5%) | per year | any real number |
| `volatility` | Annualised volatility (0.20 = 20%) | per year | > 0 |
| `expiry` | Time to expiry | years | > 0 |
| `optionType` | Option type: 1 = call, 0 = put | flag | 0 or 1 |

Additional optional parameters:

| Key | Used by | Meaning | Default |
|---|---|---|---|
| `steps` | `BINOMIAL` | Number of tree steps | 200 |
| `simulations` | `MONTE_CARLO` | Number of simulated paths | 100000 |
| `seed` | `MONTE_CARLO` | Random seed for repeatability | 42 |

## 5. Integration with the Core Engine

Every model implements the interface defined by the Core Engine:

```java
public interface PricingModel {
    String getModelName();
    PricingResult calculate(PricingRequest request);
}
```

**Flow**

1. The engine receives a `PricingRequest` containing a model name and a parameter map.
2. The engine selects the model whose `getModelName()` matches.
3. The model validates the parameters and calculates the price.
4. The model returns a `PricingResult` (`calculatedPrice`, `successful`, `message`).

On invalid input, the model returns a `PricingResult` with `successful = false` and a clear message instead of throwing an unhandled exception.

## 6. Formulas

### 6.1 Black-Scholes (European options)

```
d1 = [ ln(S / K) + (r + sigma^2 / 2) * T ] / ( sigma * sqrt(T) )
d2 = d1 - sigma * sqrt(T)

Call = S * N(d1) - K * e^(-rT) * N(d2)
Put  = K * e^(-rT) * N(-d2) - S * N(-d1)
```

Where `S` = spot, `K` = strike, `r` = rate, `sigma` = volatility, `T` = expiry, and `N(x)` is the standard normal cumulative distribution function.

### 6.2 Binomial tree (Cox-Ross-Rubinstein)

```
dt = T / n
u  = e^(sigma * sqrt(dt))
d  = 1 / u
p  = ( e^(r * dt) - d ) / ( u - d )

Option value at each node = e^(-r * dt) * [ p * V_up + (1 - p) * V_down ]
```

### 6.3 Monte Carlo (Geometric Brownian Motion)

```
S_T = S * exp( (r - sigma^2 / 2) * T + sigma * sqrt(T) * Z ),   Z ~ N(0, 1)

Price = e^(-rT) * average( payoff(S_T) )
```

## 7. Assumptions

- European exercise only (no early exercise).
- The underlying pays no dividends.
- Constant volatility and constant risk-free rate over the option's life.
- Continuous compounding.
- Prices follow Geometric Brownian Motion.

## 8. Validation and Edge Cases

| Case | Handling |
|---|---|
| Missing parameter | Return unsuccessful result naming the missing key |
| `spot <= 0` or `strike <= 0` | Return unsuccessful result |
| `volatility <= 0` | Return unsuccessful result |
| `expiry <= 0` | Return unsuccessful result |
| `optionType` not 0 or 1 | Return unsuccessful result |
| NaN or infinite input | Return unsuccessful result |
| Very small expiry | Result approaches intrinsic value; no division by zero |
| Deep in/out-of-the-money | Result stays finite and non-negative |

## 9. Test Plan

**Reference case**

| Spot | Strike | Rate | Volatility | Expiry |
|---|---|---|---|---|
| 100 | 100 | 0.05 | 0.20 | 1.0 |

| Option | Expected price |
|---|---|
| Call | 10.4506 |
| Put | 5.5735 |

**Planned checks**

- Black-Scholes matches the reference values (tolerance 1e-3).
- Put-call parity: `Call - Put = S - K * e^(-rT)`.
- Binomial price converges to Black-Scholes as steps increase.
- Monte Carlo price lies within a small tolerance of Black-Scholes for a fixed seed.
- Invalid inputs return unsuccessful results with a message.

## 10. Planned Package Structure

```
src/main/java/com/panamamatrix/pricing/
    BlackScholesModel.java
    BinomialTreeModel.java
    MonteCarloModel.java
    NormalDistribution.java
    ParameterValidator.java

src/test/java/com/panamamatrix/pricing/
    BlackScholesModelTest.java
    BinomialTreeModelTest.java
    MonteCarloModelTest.java
```

## 11. Open Questions for Team Lead

1. Are the parameter names in section 4 and the model names in section 3 acceptable?
2. `PricingResult` currently holds a single price. Should Greeks (delta, gamma, vega, theta, rho) be added later, or kept out of scope?
3. Should the engine select a model by exact `modelName` match, or through a registry?

## 12. Revision History

| Version | Date | Change |
|---|---|---|
| 0.1 | 12 Dec 2026 | Initial draft |

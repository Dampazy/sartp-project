package com.sartp.severity;

import com.sartp.model.TestCase;

import java.util.List;

public class SeverityModel {

    private final double rho;
    private final double sigma;

    
    public SeverityModel(double rho, double sigma) {
        if (rho < 0)   throw new IllegalArgumentException("rho must be >= 0, got: " + rho);
        if (sigma < 0) throw new IllegalArgumentException("sigma must be >= 0, got: " + sigma);
        this.rho   = rho;
        this.sigma = sigma;
    }

    
    public double compute(TestCase t) {
        double base = 1.0
                + rho   * (t.isSmoke() ? 1.0 : 0.0)
                + sigma * (t.isReq()   ? 1.0 : 0.0);
        return base * t.getVerdict();
    }

    
    public double[] computeAll(List<TestCase> tests) {
        double[] result = new double[tests.size()];
        for (int i = 0; i < tests.size(); i++) {
            result[i] = compute(tests.get(i));
        }
        return result;
    }

    
    public double maxSeverity() {
        return (1.0 + rho + sigma) * 2.0;
    }

    
    public String describe() {
        return String.format(
                "SeverityModel(ρ=%.1f, σ=%.1f): " +
                "smoke_bonus=+%.1f, req_bonus=+%.1f, max_f=%.1f",
                rho, sigma, rho, sigma, maxSeverity());
    }

    public double getRho()   { return rho;   }
    public double getSigma() { return sigma; }

    @Override
    public String toString() {
        return String.format("SeverityModel{rho=%.1f, sigma=%.1f}", rho, sigma);
    }
}

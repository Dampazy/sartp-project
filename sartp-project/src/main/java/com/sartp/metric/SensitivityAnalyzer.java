package com.sartp.metric;

import com.sartp.algorithm.SaRtpPrioritizer;
import com.sartp.model.TestCase;
import com.sartp.severity.SeverityModel;

import java.util.ArrayList;
import java.util.List;

public class SensitivityAnalyzer {

    private final double[] rhoValues;
    private final double[] sigmaValues;

    
    public SensitivityAnalyzer() {
        this.rhoValues   = new double[]{1.0, 2.0, 3.0};
        this.sigmaValues = new double[]{0.0, 1.0, 2.0};
    }

    
    public SensitivityAnalyzer(double[] rhoValues, double[] sigmaValues) {
        this.rhoValues   = rhoValues.clone();
        this.sigmaValues = sigmaValues.clone();
    }

    
    public void run(List<TestCase> tests) {
        System.out.println("\n=== Анализ чувствительности параметров (APFD_C) ===");

        
        System.out.printf("%-10s", "ρ \\ σ");
        for (double s : sigmaValues) System.out.printf("| σ=%-5.1f ", s);
        System.out.println();
        System.out.println("-".repeat(10 + sigmaValues.length * 10));

        double bestApfdc  = -1;
        double bestRho    = rhoValues[0];
        double bestSigma  = sigmaValues[0];

        for (double rho : rhoValues) {
            System.out.printf("ρ=%-8.1f", rho);
            for (double sigma : sigmaValues) {
                SeverityModel    model = new SeverityModel(rho, sigma);
                SaRtpPrioritizer alg   = new SaRtpPrioritizer(model);
                List<TestCase>   ord   = alg.prioritize(new ArrayList<>(tests));
                double apfdc = ApfdCalculator.calculateWithCost(ord);

                System.out.printf("| %-8.4f ", apfdc);

                if (apfdc > bestApfdc) {
                    bestApfdc = apfdc; bestRho = rho; bestSigma = sigma;
                }
            }
            System.out.println();
        }

        System.out.println("-".repeat(10 + sigmaValues.length * 10));
        System.out.printf("Лучшая конфигурация: ρ=%.1f, σ=%.1f → APFD_C=%.4f%n",
                bestRho, bestSigma, bestApfdc);
    }

    
    public double[][] computeMatrix(List<TestCase> tests) {
        double[][] matrix = new double[rhoValues.length][sigmaValues.length];
        for (int i = 0; i < rhoValues.length; i++) {
            for (int j = 0; j < sigmaValues.length; j++) {
                SeverityModel    model = new SeverityModel(rhoValues[i], sigmaValues[j]);
                SaRtpPrioritizer alg   = new SaRtpPrioritizer(model);
                List<TestCase>   ord   = alg.prioritize(new ArrayList<>(tests));
                matrix[i][j] = ApfdCalculator.calculateWithCost(ord);
            }
        }
        return matrix;
    }

    public double[] getRhoValues()   { return rhoValues.clone();   }
    public double[] getSigmaValues() { return sigmaValues.clone(); }
}

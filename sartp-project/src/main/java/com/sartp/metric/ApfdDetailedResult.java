package com.sartp.metric;

import com.sartp.model.TestCase;

import java.util.ArrayList;
import java.util.List;

public class ApfdDetailedResult {

    private final double apfd;
    private final double apfdc;
    private final List<Integer> faultPositions;   
    private final List<Double>  cumulativeCurve;  
    private final int           totalTests;
    private final int           totalFaults;

    private ApfdDetailedResult(double apfd, double apfdc,
                                List<Integer> faultPositions,
                                List<Double> cumulativeCurve,
                                int totalTests, int totalFaults) {
        this.apfd            = apfd;
        this.faultPositions  = faultPositions;
        this.cumulativeCurve = cumulativeCurve;
        this.apfdc           = apfdc;
        this.totalTests      = totalTests;
        this.totalFaults     = totalFaults;
    }

    
    public static ApfdDetailedResult compute(List<TestCase> ordered) {
        int n = ordered.size();
        List<Integer> positions = new ArrayList<>();
        List<Double>  curve     = new ArrayList<>();

        int detectedSoFar = 0;
        long totalFaults  = ordered.stream().filter(t -> t.getVerdict() >= 1).count();

        for (int i = 0; i < n; i++) {
            if (ordered.get(i).getVerdict() >= 1) {
                positions.add(i + 1);
                detectedSoFar++;
            }
            curve.add(totalFaults > 0 ? (double) detectedSoFar / totalFaults : 0.0);
        }

        double apfd  = ApfdCalculator.calculate(ordered);
        double apfdc = ApfdCalculator.calculateWithCost(ordered);

        return new ApfdDetailedResult(apfd, apfdc, positions, curve, n, (int) totalFaults);
    }

    
    public double        getApfd()           { return apfd;           }
    public double        getApfdc()          { return apfdc;          }
    public List<Integer> getFaultPositions() { return faultPositions; }
    public List<Double>  getCumulativeCurve(){ return cumulativeCurve;}
    public int           getTotalTests()     { return totalTests;     }
    public int           getTotalFaults()    { return totalFaults;    }
}

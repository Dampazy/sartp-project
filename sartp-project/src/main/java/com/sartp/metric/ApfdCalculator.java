package com.sartp.metric;

import com.sartp.model.TestCase;

import java.util.List;
import java.util.Set;

public class ApfdCalculator {

    public static double calculate(List<TestCase> ordered) {
        int n = ordered.size();
        if (n == 0) return 0.0;

        
        long m = ordered.stream().filter(t -> t.getVerdict() >= 1).count();
        if (m == 0) return 1.0; 

        double sumTF = 0.0;
        for (int i = 0; i < n; i++) {
            if (ordered.get(i).getVerdict() >= 1) {
                sumTF += (i + 1); 
            }
        }

        return 1.0 - sumTF / ((double) n * m) + 1.0 / (2.0 * n);
    }

    public static double calculateWithCost(List<TestCase> ordered) {
        int n = ordered.size();
        if (n == 0) return 0.0;

        long m = ordered.stream().filter(t -> t.getVerdict() >= 1).count();
        if (m == 0) return 1.0;

        double totalTime = ordered.stream().mapToDouble(TestCase::getCost).sum();
        if (totalTime == 0) return 0.0;

        double weightedSum = 0.0;
        double cumTime = 0.0;

        for (TestCase t : ordered) {
            cumTime += t.getCost();
            if (t.getVerdict() >= 1) {
                
                weightedSum += cumTime - t.getCost() / 2.0;
            }
        }

        return 1.0 - weightedSum / (totalTime * m) + 1.0 / (2.0 * n);
    }
}

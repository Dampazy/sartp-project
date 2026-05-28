package com.sartp.algorithm;

import com.sartp.model.TestCase;

import java.util.ArrayList;
import java.util.List;

public class CostEfficiencyPrioritizer implements Prioritizer {

    @Override
    public List<TestCase> prioritize(List<TestCase> pool) {
        List<TestCase> result = new ArrayList<>(pool);
        result.sort((a, b) -> Double.compare(score(b), score(a)));
        return result;
    }

    
    public double score(TestCase t) {
        if (t.getHistory() == 0.0) return 0.0;
        return t.getHistory() / t.getCost();
    }

    @Override
    public String getName() { return "Cost-Efficiency"; }
}

package com.sartp.algorithm;

import com.sartp.model.TestCase;

import java.util.ArrayList;
import java.util.List;

public class HistoryFreqPrioritizer implements Prioritizer {

    @Override
    public List<TestCase> prioritize(List<TestCase> pool) {
        List<TestCase> result = new ArrayList<>(pool);
        result.sort((a, b) -> Double.compare(b.getHistory(), a.getHistory()));
        return result;
    }

    @Override
    public String getName() { return "History Frequency"; }
}

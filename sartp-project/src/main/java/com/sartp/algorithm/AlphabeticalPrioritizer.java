package com.sartp.algorithm;

import com.sartp.model.TestCase;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AlphabeticalPrioritizer implements Prioritizer {

    @Override
    public List<TestCase> prioritize(List<TestCase> pool) {
        List<TestCase> result = new ArrayList<>(pool);
        result.sort(Comparator.comparing(TestCase::getId));
        return result;
    }

    @Override
    public String getName() { return "Alphabetical"; }
}

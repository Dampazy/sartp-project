package com.sartp.algorithm;

import com.sartp.model.TestCase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomPrioritizer implements Prioritizer {

    private final Random rng;

    public RandomPrioritizer(long seed) {
        this.rng = new Random(seed);
    }

    @Override
    public List<TestCase> prioritize(List<TestCase> pool) {
        List<TestCase> result = new ArrayList<>(pool);
        Collections.shuffle(result, rng);
        return result;
    }

    @Override
    public String getName() { return "Random"; }
}

package com.sartp.algorithm;

import com.sartp.model.TestCase;
import java.util.List;

public interface Prioritizer {

    
    List<TestCase> prioritize(List<TestCase> pool);

    
    String getName();
}

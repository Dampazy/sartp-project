package com.sartp.model;

import java.util.List;

public class TestSuiteStats {

    private final int    total;
    private final int    smokeCount;
    private final int    reqCount;
    private final int    faultyCount;   
    private final int    failedCount;   
    private final int    totalCost;
    private final double avgHistory;
    private final double avgCost;
    private final double failureRate;   

    private TestSuiteStats(int total, int smokeCount, int reqCount,
                           int faultyCount, int failedCount,
                           int totalCost, double avgHistory, double avgCost) {
        this.total       = total;
        this.smokeCount  = smokeCount;
        this.reqCount    = reqCount;
        this.faultyCount = faultyCount;
        this.failedCount = failedCount;
        this.totalCost   = totalCost;
        this.avgHistory  = avgHistory;
        this.avgCost     = avgCost;
        this.failureRate = total > 0 ? (double) faultyCount / total : 0.0;
    }

    
    public static TestSuiteStats compute(List<TestCase> tests) {
        if (tests == null || tests.isEmpty()) {
            return new TestSuiteStats(0, 0, 0, 0, 0, 0, 0.0, 0.0);
        }
        int smoke = 0, req = 0, faulty = 0, failed = 0, cost = 0;
        double histSum = 0.0;

        for (TestCase t : tests) {
            if (t.isSmoke())       smoke++;
            if (t.isReq())         req++;
            if (t.getVerdict() >= 1) faulty++;
            if (t.getVerdict() == 2) failed++;
            cost    += t.getCost();
            histSum += t.getHistory();
        }
        int n = tests.size();
        return new TestSuiteStats(n, smoke, req, faulty, failed,
                cost, histSum / n, (double) cost / n);
    }

    
    public void print() {
        System.out.println("=== Характеристики тестового набора ===");
        System.out.printf("  Всего тестов:          %d%n",  total);
        System.out.printf("  Дымовых (smoke):       %d%n",  smokeCount);
        System.out.printf("  Критических (req):     %d%n",  reqCount);
        System.out.printf("  С дефектами (v>=1):    %d%n",  faultyCount);
        System.out.printf("  Упавших (failed):      %d%n",  failedCount);
        System.out.printf("  Коэф. отказов:         %.1f%%%n", failureRate * 100);
        System.out.printf("  Суммарная стоимость:   %d%n",  totalCost);
        System.out.printf("  Средняя стоимость:     %.1f%n", avgCost);
        System.out.printf("  Средняя частота откз.: %.3f%n", avgHistory);
    }

    
    public int    getTotal()       { return total;       }
    public int    getSmokeCount()  { return smokeCount;  }
    public int    getReqCount()    { return reqCount;    }
    public int    getFaultyCount() { return faultyCount; }
    public int    getFailedCount() { return failedCount; }
    public int    getTotalCost()   { return totalCost;   }
    public double getAvgHistory()  { return avgHistory;  }
    public double getAvgCost()     { return avgCost;     }
    public double getFailureRate() { return failureRate; }
}

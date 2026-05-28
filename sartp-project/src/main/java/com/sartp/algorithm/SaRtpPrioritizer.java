package com.sartp.algorithm;

import com.sartp.model.TestCase;
import com.sartp.severity.SeverityModel;

import java.util.ArrayList;
import java.util.List;

public class SaRtpPrioritizer implements Prioritizer {

    private final SeverityModel model;

    public SaRtpPrioritizer(SeverityModel model) {
        if (model == null) throw new IllegalArgumentException("model must not be null");
        this.model = model;
    }

    @Override
    public List<TestCase> prioritize(List<TestCase> pool) {
        List<TestCase> result = new ArrayList<>(pool);
        result.sort((a, b) -> {
            double sa = score(a);
            double sb = score(b);

            int cmp = Double.compare(sb, sa); 
            if (cmp != 0) return cmp;

            
            if (a.isReq()   != b.isReq())    return a.isReq()   ? -1 : 1;
            if (a.isSmoke() != b.isSmoke())  return a.isSmoke() ? -1 : 1;
            return a.getId().compareTo(b.getId());
        });
        return result;
    }

    
    public double score(TestCase t) {
        double severity = model.compute(t);
        if (severity == 0.0) return 0.0;
        return t.getHistory() * severity / t.getCost();
    }

    
    public double[] scoreAll(List<TestCase> ordered) {
        double[] scores = new double[ordered.size()];
        for (int i = 0; i < ordered.size(); i++) {
            scores[i] = score(ordered.get(i));
        }
        return scores;
    }

    
    public void explainOrder(List<TestCase> ordered, int topN) {
        System.out.println("\n--- Детализация SA-RTP (топ-" + topN + ") ---");
        System.out.printf("  %-12s | %-5s | %-5s | %-5s | %-7s | %-7s | %-6s%n",
                "ID", "hist", "sev", "cost", "score", "verdict", "attr");
        System.out.println("  " + "-".repeat(62));
        for (int i = 0; i < Math.min(topN, ordered.size()); i++) {
            TestCase t = ordered.get(i);
            System.out.printf("  %-12s | %-5.3f | %-5.2f | %-5d | %-7.4f | %-7s | %s%n",
                    t.getId(),
                    t.getHistory(),
                    model.compute(t),
                    t.getCost(),
                    score(t),
                    t.verdictLabel(),
                    t.attributeTags());
        }
    }

    public SeverityModel getModel() { return model; }

    @Override
    public String getName() { return "SA-RTP"; }
}

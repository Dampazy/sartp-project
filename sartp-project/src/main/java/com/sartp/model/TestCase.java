package com.sartp.model;

import java.util.Objects;

public class TestCase {

    private final String  id;
    private final boolean smoke;
    private final boolean req;
    private final double  history;
    private final int     cost;
    private final int     verdict;

    public TestCase(String id, boolean smoke, boolean req,
                    double history, int cost, int verdict) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("id must not be blank");
        if (history < 0.0 || history > 1.0)
            throw new IllegalArgumentException("history must be in [0, 1], got: " + history);
        if (cost <= 0)
            throw new IllegalArgumentException("cost must be > 0, got: " + cost);
        if (verdict < 0 || verdict > 2)
            throw new IllegalArgumentException("verdict must be 0, 1 or 2, got: " + verdict);
        this.id      = id;
        this.smoke   = smoke;
        this.req     = req;
        this.history = history;
        this.cost    = cost;
        this.verdict = verdict;
    }

    
    public String  getId()      { return id;      }
    public boolean isSmoke()    { return smoke;   }
    public boolean isReq()      { return req;     }
    public double  getHistory() { return history; }
    public int     getCost()    { return cost;    }
    public int     getVerdict() { return verdict; }

    
    public String verdictLabel() {
        return switch (verdict) {
            case 0  -> "passed";
            case 1  -> "inconclusive";
            default -> "failed";
        };
    }

    
    public String attributeTags() {
        StringBuilder sb = new StringBuilder("[");
        sb.append(smoke ? "S" : "-");
        sb.append(req   ? "R" : "-");
        sb.append("]");
        return sb.toString();
    }

    

    public static Builder builder(String id) { return new Builder(id); }

    public static class Builder {
        private final String id;
        private boolean smoke   = false;
        private boolean req     = false;
        private double  history = 0.0;
        private int     cost    = 10;
        private int     verdict = 0;

        private Builder(String id) { this.id = id; }

        public Builder smoke(boolean v)   { this.smoke   = v; return this; }
        public Builder req(boolean v)     { this.req     = v; return this; }
        public Builder history(double v)  { this.history = v; return this; }
        public Builder cost(int v)        { this.cost    = v; return this; }
        public Builder verdict(int v)     { this.verdict = v; return this; }

        public TestCase build() {
            return new TestCase(id, smoke, req, history, cost, verdict);
        }
    }

    

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestCase)) return false;
        return Objects.equals(id, ((TestCase) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format(
                "TestCase{id='%s', smoke=%b, req=%b, history=%.3f, cost=%d, verdict=%s}",
                id, smoke, req, history, cost, verdictLabel());
    }
}

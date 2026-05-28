package com.sartp.model;

public class BenchmarkResult {

    private final String algorithmName;
    private final double apfd;
    private final double apfdc;
    private final long   runtimeMs;
    private final int    numTests;
    private final int    numFaulty;

    public BenchmarkResult(String algorithmName, double apfd, double apfdc,
                           long runtimeMs, int numTests, int numFaulty) {
        this.algorithmName = algorithmName;
        this.apfd          = apfd;
        this.apfdc         = apfdc;
        this.runtimeMs     = runtimeMs;
        this.numTests      = numTests;
        this.numFaulty     = numFaulty;
    }

    public String getAlgorithmName() { return algorithmName; }
    public double getApfd()          { return apfd;          }
    public double getApfdc()         { return apfdc;         }
    public long   getRuntimeMs()     { return runtimeMs;     }
    public int    getNumTests()      { return numTests;      }
    public int    getNumFaulty()     { return numFaulty;     }

    
    public String toTableRow() {
        return String.format("%-16s | %-8.4f | %-8.4f | %d мс",
                algorithmName, apfd, apfdc, runtimeMs);
    }

    @Override
    public String toString() {
        return String.format("BenchmarkResult{alg='%s', APFD=%.4f, APFD_C=%.4f, ms=%d}",
                algorithmName, apfd, apfdc, runtimeMs);
    }
}

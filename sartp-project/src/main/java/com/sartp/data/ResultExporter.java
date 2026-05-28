package com.sartp.data;

import com.sartp.model.BenchmarkResult;
import com.sartp.model.TestCase;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ResultExporter {

    private static final String TS_FORMAT = "yyyy-MM-dd HH:mm:ss";

    
    public static void saveCsv(List<BenchmarkResult> results, String filePath) throws IOException {
        boolean exists = new File(filePath).exists();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath, true), "UTF-8"))) {
            if (!exists) {
                pw.println("sep=;"); 
                pw.println("timestamp;algorithm;apfd;apfdc;runtime_ms;num_tests;num_faulty");
            }
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern(TS_FORMAT));
            for (BenchmarkResult r : results) {
                pw.printf("%s;%s;%.4f;%.4f;%d;%d;%d%n",
                        ts, r.getAlgorithmName(),
                        r.getApfd(), r.getApfdc(),
                        r.getRuntimeMs(), r.getNumTests(), r.getNumFaulty());
            }
        }
    }

    
    public static void saveJson(List<BenchmarkResult> results, String filePath) throws IOException {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern(TS_FORMAT));
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < results.size(); i++) {
            BenchmarkResult r = results.get(i);
            sb.append("  {\n");
            sb.append(String.format("    \"timestamp\": \"%s\",%n", ts));
            sb.append(String.format("    \"algorithm\": \"%s\",%n", r.getAlgorithmName()));
            sb.append(String.format("    \"apfd\": %.4f,%n",   r.getApfd()));
            sb.append(String.format("    \"apfdc\": %.4f,%n",  r.getApfdc()));
            sb.append(String.format("    \"runtime_ms\": %d,%n", r.getRuntimeMs()));
            sb.append(String.format("    \"num_tests\": %d,%n",  r.getNumTests()));
            sb.append(String.format("    \"num_faulty\": %d%n",  r.getNumFaulty()));
            sb.append(i < results.size() - 1 ? "  },\n" : "  }\n");
        }
        sb.append("]");
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), "UTF-8"))) {
            pw.print(sb);
        }
    }

    
    public static void saveOrderedCsv(List<TestCase> ordered,
                                      double[] scores,
                                      String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), "UTF-8"))) {
            pw.println("rank,id,smoke,req,history,cost,verdict,score");
            for (int i = 0; i < ordered.size(); i++) {
                TestCase t = ordered.get(i);
                double sc  = (scores != null && i < scores.length) ? scores[i] : Double.NaN;
                pw.printf("%d,%s,%b,%b,%.4f,%d,%d,%.6f%n",
                        i + 1, t.getId(), t.isSmoke(), t.isReq(),
                        t.getHistory(), t.getCost(), t.getVerdict(), sc);
            }
        }
    }

    
    public static void ensureDir(String dirPath) {
        new File(dirPath).mkdirs();
    }
}

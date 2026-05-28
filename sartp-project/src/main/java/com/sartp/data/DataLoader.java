package com.sartp.data;

import com.sartp.model.TestCase;

import java.io.*;
import java.util.*;

public class DataLoader {

    
    
    

    
    public static List<TestCase> generateSynthetic(int numTests, long seed) {
        Random rng = new Random(seed);
        List<TestCase> tests = new ArrayList<>();

        int smokeCount  = Math.max(1, (int)(numTests * 0.20));
        int reqCount    = Math.max(1, (int)(numTests * 0.25));
        int normalCount = numTests - smokeCount - reqCount;

        
        for (int i = 0; i < smokeCount; i++) {
            double history = 0.5 + rng.nextDouble() * 0.5; 
            int    cost    = 5 + rng.nextInt(20);           
            int    verdict = rng.nextDouble() < history ? 2 : 0;
            tests.add(new TestCase(
                    String.format("SMOKE-%02d", i + 1),
                    true, false, round(history), cost, verdict));
        }

        
        for (int i = 0; i < reqCount; i++) {
            double history = 0.3 + rng.nextDouble() * 0.4; 
            int    cost    = 20 + rng.nextInt(60);          
            int    verdict = sampleVerdict(rng, history);
            tests.add(new TestCase(
                    String.format("REQ-%02d", i + 1),
                    false, true, round(history), cost, verdict));
        }

        
        for (int i = 0; i < normalCount; i++) {
            double history = rng.nextDouble() * 0.6;   
            int    cost    = 10 + rng.nextInt(100);     
            int    verdict = sampleVerdict(rng, history);
            tests.add(new TestCase(
                    String.format("TC-%02d", i + 1),
                    false, false, round(history), cost, verdict));
        }

        Collections.shuffle(tests, rng); 
        return tests;
    }

    
    
    

    
    public static List<TestCase> loadCsv(String filePath) throws IOException {
        List<TestCase> tests = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (header) { header = false; continue; } 

                String[] p = line.split(",");
                if (p.length < 6) {
                    System.err.println("Пропускаем строку (недостаточно полей): " + line);
                    continue;
                }
                try {
                    String  id      = p[0].trim();
                    boolean smoke   = Boolean.parseBoolean(p[1].trim());
                    boolean req     = Boolean.parseBoolean(p[2].trim());
                    double  history = Double.parseDouble(p[3].trim());
                    int     cost    = Integer.parseInt(p[4].trim());
                    int     verdict = Integer.parseInt(p[5].trim());
                    tests.add(new TestCase(id, smoke, req, history, cost, verdict));
                } catch (Exception e) {
                    System.err.println("Ошибка парсинга строки: " + line + " — " + e.getMessage());
                }
            }
        }
        return tests;
    }

    
    public static void saveCsv(List<TestCase> tests, String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), "UTF-8"))) {
            pw.println("id,smoke,req,history,cost,verdict");
            for (TestCase t : tests) {
                pw.printf("%s,%b,%b,%.4f,%d,%d%n",
                        t.getId(), t.isSmoke(), t.isReq(),
                        t.getHistory(), t.getCost(), t.getVerdict());
            }
        }
    }

    
    
    

    
    public static List<TestCase> loadJson(String filePath) throws IOException {
        List<TestCase> tests = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        String json = sb.toString().trim();
        
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]"))   json = json.substring(0, json.length() - 1);

        
        String[] objects = json.split("\\},\\s*\\{");
        for (String obj : objects) {
            obj = obj.replace("{", "").replace("}", "").trim();
            if (obj.isEmpty()) continue;
            Map<String, String> fields = parseJsonObject(obj);
            try {
                String  id      = fields.getOrDefault("id", "").replace("\"", "").trim();
                boolean smoke   = Boolean.parseBoolean(fields.getOrDefault("smoke", "false").trim());
                boolean req     = Boolean.parseBoolean(fields.getOrDefault("req",   "false").trim());
                double  history = Double.parseDouble(fields.getOrDefault("history", "0").trim());
                int     cost    = Integer.parseInt(fields.getOrDefault("cost", "10").trim());
                int     verdict = Integer.parseInt(fields.getOrDefault("verdict", "0").trim());
                if (!id.isEmpty()) {
                    tests.add(new TestCase(id, smoke, req, history, cost, verdict));
                }
            } catch (Exception e) {
                System.err.println("Ошибка парсинга объекта JSON: " + obj + " — " + e.getMessage());
            }
        }
        return tests;
    }

    
    public static void saveJson(List<TestCase> tests, String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), "UTF-8"))) {
            pw.println("[");
            for (int i = 0; i < tests.size(); i++) {
                TestCase t = tests.get(i);
                pw.printf("  {\"id\":\"%s\",\"smoke\":%b,\"req\":%b," +
                          "\"history\":%.4f,\"cost\":%d,\"verdict\":%d}%s%n",
                        t.getId(), t.isSmoke(), t.isReq(),
                        t.getHistory(), t.getCost(), t.getVerdict(),
                        i < tests.size() - 1 ? "," : "");
            }
            pw.println("]");
        }
    }

    
    
    

    private static Map<String, String> parseJsonObject(String obj) {
        Map<String, String> map = new LinkedHashMap<>();
        
        String[] pairs = obj.split(",(?=\\s*\"\\w+\"\\s*:)");
        for (String pair : pairs) {
            int colon = pair.indexOf(':');
            if (colon < 0) continue;
            String key   = pair.substring(0, colon).trim().replace("\"", "");
            String value = pair.substring(colon + 1).trim().replace("\"", "");
            map.put(key, value);
        }
        return map;
    }

    private static int sampleVerdict(Random rng, double history) {
        double r = rng.nextDouble();
        if (r < history * 0.7) return 2; 
        if (r < history)       return 1; 
        return 0;                         
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}

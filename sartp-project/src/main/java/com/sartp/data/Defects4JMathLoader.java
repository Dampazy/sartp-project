package com.sartp.data;

import com.sartp.model.TestCase;

import java.io.*;
import java.net.URL;
import java.util.*;

public class Defects4JMathLoader {

    private static final String RESOURCE_PATH = "/defects4j_math.json";

    
    public static List<TestCase> load() throws IOException {
        URL url = Defects4JMathLoader.class.getResource(RESOURCE_PATH);
        if (url == null) {
            throw new IOException("Ресурс не найден: " + RESOURCE_PATH);
        }
        try (InputStream is = url.openStream()) {
            return parseJson(is);
        }
    }

    
    public static void printInfo() {
        System.out.println("  Источник: Defects4J — Apache Commons Math (bugs 1–30)");
        System.out.println("  Репозиторий: https://github.com/rjust/defects4j");
        System.out.println("  Тестов: 113 классов (числовые алгоритмы, ОДУ, оптимизация, статистика)");
        System.out.println("  История: частота участия теста в 30 реальных дефектах");
        System.out.println("  Активные баги в текущей версии:");
        System.out.println("    Math-1  FractionTest/BigFractionTest — digitLimitConstructor");
        System.out.println("    Math-5  ComplexTest                  — reciprocal of zero");
        System.out.println("    Math-7  DormandPrince853IntegratorTest — events scheduling");
        System.out.println("    Math-10 DerivativeStructureTest      — atan2 special cases");
        System.out.println("    Math-15 FastMathTest                 — MATH-904 trig precision");
        System.out.println("    Math-30 MannWhitneyUTestTest         — big dataset U-test");
    }

    
    
    

    private static List<TestCase> parseJson(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }

        String json = sb.toString().trim();
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]"))   json = json.substring(0, json.length() - 1);

        List<TestCase> result = new ArrayList<>();
        String[] objects = json.split("\\},\\s*\\{");
        for (String obj : objects) {
            obj = obj.replace("{", "").replace("}", "").trim();
            if (obj.isEmpty()) continue;
            Map<String, String> fields = parseFields(obj);
            try {
                String  id      = fields.getOrDefault("id", "").replace("\"", "").trim();
                boolean smoke   = Boolean.parseBoolean(fields.getOrDefault("smoke",   "false").trim());
                boolean req     = Boolean.parseBoolean(fields.getOrDefault("req",     "false").trim());
                double  history = Double.parseDouble(  fields.getOrDefault("history", "0").trim());
                int     cost    = Integer.parseInt(    fields.getOrDefault("cost",    "10").trim());
                int     verdict = Integer.parseInt(    fields.getOrDefault("verdict", "0").trim());
                if (!id.isEmpty()) {
                    result.add(new TestCase(id, smoke, req, history, cost, verdict));
                }
            } catch (Exception e) {
                System.err.println("Ошибка парсинга: " + obj + " — " + e.getMessage());
            }
        }
        return result;
    }

    private static Map<String, String> parseFields(String obj) {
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
}

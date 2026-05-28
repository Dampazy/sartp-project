package com.sartp;

import com.sartp.algorithm.*;
import com.sartp.data.DataLoader;
import com.sartp.data.Defects4JLoader;
import com.sartp.data.Defects4JMathLoader;
import com.sartp.data.ResultExporter;
import com.sartp.metric.ApfdCalculator;
import com.sartp.metric.ApfdDetailedResult;
import com.sartp.metric.SensitivityAnalyzer;
import com.sartp.model.BenchmarkResult;
import com.sartp.model.TestCase;
import com.sartp.model.TestSuiteStats;
import com.sartp.severity.SeverityModel;

import java.util.*;

public class Main {

    private static final int    RANDOM_RUNS   = 30;
    private static final double DEFAULT_RHO   = 2.0;
    private static final double DEFAULT_SIGMA = 1.0;
    private static final int    DEFAULT_TESTS = 20;
    private static final long   FIXED_SEED    = 42L;
    private static final String RESULTS_DIR   = "results";

    
    private static final List<BenchmarkResult> sessionResults = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ResultExporter.ensureDir(RESULTS_DIR);

        SeverityModel model = new SeverityModel(DEFAULT_RHO, DEFAULT_SIGMA);
        System.out.println("=== SA-RTP Benchmark ===");
        System.out.println("Алгоритм: Severity-Aware Regression Test Prioritization");
        System.out.println(model.describe());
        System.out.println();

        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> runSynthetic(sc, model);
                case "2" -> runFromCsv(sc, model);
                case "3" -> runFromJson(sc, model);
                case "4" -> runSensitivity(sc);
                case "5" -> runDetail(sc, model);
                case "6" -> runDefects4JLang(model);
                case "7" -> runDefects4JMath(model);
                case "0" -> {
                    saveSessionResults();
                    System.out.println("Выход.");
                    sc.close();
                    return;
                }
                default  -> System.out.println("Введите 0-7.");
            }
            System.out.println("\nНажмите Enter для продолжения...");
            sc.nextLine();
        }
    }

    
    
    

    private static void runSynthetic(Scanner sc, SeverityModel model) {
        int n = readInt(sc, "Количество тестов (Enter = " + DEFAULT_TESTS + "): ", DEFAULT_TESTS);
        List<TestCase> tests = DataLoader.generateSynthetic(n, FIXED_SEED);
        System.out.printf("%nСгенерировано %d тестов (seed=%d)%n", tests.size(), FIXED_SEED);
        runBenchmark(tests, model);
    }

    private static void runFromCsv(Scanner sc, SeverityModel model) {
        System.out.print("Путь к CSV-файлу: ");
        String path = sc.nextLine().trim();
        try {
            List<TestCase> tests = DataLoader.loadCsv(path);
            System.out.printf("%nЗагружено %d тестов из %s%n", tests.size(), path);
            runBenchmark(tests, model);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private static void runFromJson(Scanner sc, SeverityModel model) {
        System.out.print("Путь к JSON-файлу: ");
        String path = sc.nextLine().trim();
        try {
            List<TestCase> tests = DataLoader.loadJson(path);
            System.out.printf("%nЗагружено %d тестов из %s%n", tests.size(), path);
            runBenchmark(tests, model);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private static void runSensitivity(Scanner sc) {
        int n = readInt(sc, "Количество тестов для анализа (Enter = 20): ", DEFAULT_TESTS);
        List<TestCase> tests = DataLoader.generateSynthetic(n, FIXED_SEED);
        new SensitivityAnalyzer().run(tests);
    }

    
    private static void runDetail(Scanner sc, SeverityModel model) {
        int n = readInt(sc, "Количество тестов (Enter = 20): ", DEFAULT_TESTS);
        List<TestCase> tests = DataLoader.generateSynthetic(n, FIXED_SEED);

        SaRtpPrioritizer sartp   = new SaRtpPrioritizer(model);
        List<TestCase>   ordered = sartp.prioritize(new ArrayList<>(tests));

        TestSuiteStats.compute(tests).print();
        sartp.explainOrder(ordered, Math.min(10, ordered.size()));

        ApfdDetailedResult detail = ApfdDetailedResult.compute(ordered);
        System.out.printf("%nAPFD = %.4f  |  APFD_C = %.4f%n",
                detail.getApfd(), detail.getApfdc());

        
        try {
            String outPath = RESULTS_DIR + "/sartp_order.csv";
            ResultExporter.saveOrderedCsv(ordered, sartp.scoreAll(ordered), outPath);
            System.out.println("Порядок сохранён: " + outPath);
        } catch (Exception e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    
    private static void runDefects4JLang(SeverityModel model) {
        System.out.println("\n=== Defects4J — Apache Commons Lang ===");
        Defects4JLoader.printInfo();
        System.out.println();
        try {
            List<TestCase> tests = Defects4JLoader.load();
            System.out.printf("Загружено %d тестов из Defects4J Lang.%n", tests.size());
            runBenchmark(tests, model);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки Defects4J данных: " + e.getMessage());
        }
    }

    
    private static void runDefects4JMath(SeverityModel model) {
        System.out.println("\n=== Defects4J — Apache Commons Math ===");
        Defects4JMathLoader.printInfo();
        System.out.println();
        try {
            List<TestCase> tests = Defects4JMathLoader.load();
            System.out.printf("Загружено %d тестов из Defects4J Math.%n", tests.size());
            runBenchmark(tests, model);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки Defects4J Math данных: " + e.getMessage());
        }
    }

    
    
    

    private static void runBenchmark(List<TestCase> tests, SeverityModel model) {
        if (tests.isEmpty()) { System.err.println("Пустой список тестов."); return; }

        TestSuiteStats.compute(tests).print();

        
        List<Prioritizer> algorithms = List.of(
                new RandomPrioritizer(FIXED_SEED),
                new AlphabeticalPrioritizer(),
                new HistoryFreqPrioritizer(),
                new CostEfficiencyPrioritizer(),
                new SaRtpPrioritizer(model)
        );

        List<BenchmarkResult> results = collectMetrics(tests, algorithms);
        printResultsTable(results, tests.size(),
                (int) tests.stream().filter(t -> t.getVerdict() >= 1).count());
        sessionResults.addAll(results);
    }

    private static List<BenchmarkResult> collectMetrics(List<TestCase> tests,
                                                         List<Prioritizer> algorithms) {
        List<BenchmarkResult> results = new ArrayList<>();
        int numFaulty = (int) tests.stream().filter(t -> t.getVerdict() >= 1).count();

        for (Prioritizer alg : algorithms) {
            long start;
            double apfd, apfdc;

            if ("Random".equals(alg.getName())) {
                double sumApfd = 0, sumApfdc = 0;
                start = System.currentTimeMillis();
                for (int r = 0; r < RANDOM_RUNS; r++) {
                    List<TestCase> ord = new RandomPrioritizer(r).prioritize(new ArrayList<>(tests));
                    sumApfd  += ApfdCalculator.calculate(ord);
                    sumApfdc += ApfdCalculator.calculateWithCost(ord);
                }
                long ms = System.currentTimeMillis() - start;
                apfd  = sumApfd  / RANDOM_RUNS;
                apfdc = sumApfdc / RANDOM_RUNS;
                results.add(new BenchmarkResult("Random", apfd, apfdc, ms / RANDOM_RUNS,
                        tests.size(), numFaulty));
            } else {
                start = System.currentTimeMillis();
                List<TestCase> ord = alg.prioritize(new ArrayList<>(tests));
                long ms = System.currentTimeMillis() - start;
                apfd  = ApfdCalculator.calculate(ord);
                apfdc = ApfdCalculator.calculateWithCost(ord);
                results.add(new BenchmarkResult(alg.getName(), apfd, apfdc, ms,
                        tests.size(), numFaulty));
            }
        }
        return results;
    }

    
    
    

    private static void printResultsTable(List<BenchmarkResult> results,
                                           int numTests, int numFaulty) {
        System.out.println("\n--- РЕЗУЛЬТАТЫ ---");
        System.out.printf("%-16s | %-8s | %-8s | %s%n",
                "Алгоритм", "APFD", "APFD_C", "мс");
        System.out.println("-".repeat(42));

        String bestName = null; double bestApfd = -1;
        for (BenchmarkResult r : results) {
            System.out.println(r.toTableRow());
            if (r.getApfd() > bestApfd) {
                bestApfd = r.getApfd(); bestName = r.getAlgorithmName();
            }
        }
        System.out.println("-".repeat(42));
        System.out.printf("Лучший: %s  (APFD = %.4f, n=%d, faulty=%d)%n",
                bestName, bestApfd, numTests, numFaulty);
    }

    
    
    

    private static void saveSessionResults() {
        if (sessionResults.isEmpty()) return;
        try {
            String csvPath  = RESULTS_DIR + "/results.csv";
            String jsonPath = RESULTS_DIR + "/results.json";
            ResultExporter.saveCsv(sessionResults,  csvPath);
            ResultExporter.saveJson(sessionResults, jsonPath);
            System.out.println("Результаты сохранены:");
            System.out.println("  CSV:  " + csvPath);
            System.out.println("  JSON: " + jsonPath);
        } catch (Exception e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    
    
    

    private static void printMenu() {
        System.out.println("\n=== SA-RTP Benchmark ===");
        System.out.println("1. Синтетические данные");
        System.out.println("2. Загрузить CSV-файл");
        System.out.println("3. Загрузить JSON-файл");
        System.out.println("4. Анализ чувствительности (ρ/σ)");
        System.out.println("5. Детализированный вывод SA-RTP");
        System.out.println("6. Defects4J Lang (реальные данные, 65 тестов)");
        System.out.println("7. Defects4J Math (реальные данные, 113 тестов)");
        System.out.println("0. Выход (сохранить результаты)");
        System.out.print("Выбор: ");
    }

    private static int readInt(Scanner sc, String prompt, int def) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        if (s.isEmpty()) return def;
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { return def; }
    }
}

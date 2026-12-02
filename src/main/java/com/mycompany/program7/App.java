package com.mycompany.program7;

import java.util.Locale;
import java.util.Scanner;

/** Command-line application for Program 7. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        if (args.length == 1 && "--jenkins".equals(args[0])) {
            for (int testNumber = 1; testNumber <= 4; testNumber++) {
                printExample(testNumber);
            }
            return;
        }
        if (args.length == 2 && "--test".equals(args[0])) {
            try {
                printExample(Integer.parseInt(args[1]));
            } catch (IllegalArgumentException exception) {
                System.err.println(exception.getMessage());
                printUsage();
            }
            return;
        }
        if (args.length != 0) {
            printUsage();
            return;
        }
        runInteractive();
    }

    private static void printExample(int testNumber) {
        Program7Examples.Example example = Program7Examples.forTest(testNumber);
        RegressionResult result = RegressionAnalysis.analyze(
                example.x(), example.y(), example.estimatedX());
        printResult(example.description(), example.x().length, example.estimatedX(), result);
    }

    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in).useLocale(Locale.US);
        System.out.println("Ingresa los pares históricos x,y para el análisis de regresión.");
        System.out.print("Número de pares (mínimo 3): ");
        if (!scanner.hasNextInt()) {
            System.err.println("Debes ingresar un número entero de pares.");
            return;
        }

        int sampleSize = scanner.nextInt();
        if (sampleSize < 3) {
            System.err.println("Se requieren al menos tres pares x,y.");
            return;
        }

        double[] x = new double[sampleSize];
        double[] y = new double[sampleSize];
        for (int index = 0; index < sampleSize; index++) {
            System.out.printf("Par %d — x: ", index + 1);
            if (!scanner.hasNextDouble()) {
                System.err.println("El valor x debe ser numérico.");
                return;
            }
            x[index] = scanner.nextDouble();

            System.out.printf("Par %d — y: ", index + 1);
            if (!scanner.hasNextDouble()) {
                System.err.println("El valor y debe ser numérico.");
                return;
            }
            y[index] = scanner.nextDouble();
        }

        System.out.print("Estimación x para la que se calculará y: ");
        if (!scanner.hasNextDouble()) {
            System.err.println("La estimación x debe ser numérica.");
            return;
        }
        double estimatedX = scanner.nextDouble();

        try {
            RegressionResult result = RegressionAnalysis.analyze(x, y, estimatedX);
            printResult("Análisis ingresado por el usuario", sampleSize, estimatedX, result);
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
        }
    }

    private static void printResult(
            String title, int sampleSize, double estimatedX, RegressionResult result) {
        System.out.println();
        System.out.println("=== " + title + " ===");
        System.out.printf(Locale.US, "n = %d, estimación x = %.3f%n", sampleSize, estimatedX);
        System.out.printf(Locale.US, "r(x,y) = %.9f%n", result.correlation());
        System.out.printf(Locale.US, "r² = %.9f%n", result.coefficientOfDetermination());
        System.out.printf(Locale.US, "Estadístico t = %.9f%n", result.tStatistic());
        System.out.printf(Locale.US, "Área de cola = %.8E%n", result.tailArea());
        System.out.println("Significancia: " + result.significanceInterpretation());
        System.out.printf(Locale.US, "β0 = %.9f%n", result.beta0());
        System.out.printf(Locale.US, "β1 = %.9f%n", result.beta1());
        System.out.printf(Locale.US, "Predicción y_k = %.9f%n", result.prediction());
        System.out.printf(Locale.US, "Rango de predicción (70%%) = %.9f%n", result.predictionRange());
        System.out.printf(Locale.US, "UPI (70%%) = %.9f%n", result.upperPredictionInterval());
        System.out.printf(Locale.US, "LPI (70%%) = %.9f%n", result.lowerPredictionInterval());
    }

    private static void printUsage() {
        System.err.println("Uso:");
        System.err.println("  java -jar program-7a-1.0-SNAPSHOT.jar");
        System.err.println("  java -jar program-7a-1.0-SNAPSHOT.jar --test <1|2|3|4>");
        System.err.println("  java -jar program-7a-1.0-SNAPSHOT.jar --jenkins");
    }
}

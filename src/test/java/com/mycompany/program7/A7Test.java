package com.mycompany.program7;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/** Tests the calculations and required scenarios from Program 7. */
class A7Test {

    @Test
    void testOneMatchesThePdfReferenceValues() {
        assertMatchesReference(
                1,
                0.954496574,
                0.91106371,
                1.77517e-5,
                -22.55253275,
                1.727932426,
                644.4293838,
                230.0017197,
                874.4311035,
                414.427664);
    }

    @Test
    void testTwoMatchesThePdfReferenceValues() {
        assertMatchesReference(
                2,
                0.933306898,
                0.871061766,
                7.98203e-5,
                -4.038881575,
                0.16812665,
                60.85800528,
                27.55764748,
                88.41565276,
                33.3003578);
    }

    @Test
    void testThreeUsesProgramsTwoThreeFiveAndSixSizeData() {
        assertMatchesReference(
                3,
                0.977908155,
                0.956304359,
                2.20918455e-2,
                -22.152173913,
                1.019565217,
                296.971739130,
                56.409944521,
                353.381683652,
                240.561794609);
    }

    @Test
    void testFourUsesProgramsTwoThreeFiveAndSixTimeData() {
        assertMatchesReference(
                4,
                -0.012878992,
                0.000165868,
                9.87121008e-1,
                13.748188406,
                -0.000362319,
                13.634782609,
                7.281028100,
                20.915810709,
                6.353754509);
    }

    @Test
    void regressionWorksWithFourHistoricalPairs() {
        RegressionResult result = RegressionAnalysis.analyze(
                new double[] {99, 150, 128, 302},
                new double[] {132, 272, 291, 331},
                95);

        assertEquals(4, result.sampleSize());
        assertTrue(Double.isFinite(result.correlation()));
        assertTrue(Double.isFinite(result.tailArea()));
        assertTrue(Double.isFinite(result.beta0()));
        assertTrue(Double.isFinite(result.beta1()));
        assertTrue(Double.isFinite(result.prediction()));
        assertTrue(result.upperPredictionInterval() > result.lowerPredictionInterval());
    }

    @Test
    void perfectLinearDataHasZeroPredictionRangeAndZeroTailArea() {
        RegressionResult result = RegressionAnalysis.analyze(
                new double[] {1, 2, 3, 4},
                new double[] {3, 5, 7, 9},
                5);

        assertEquals(1.0, result.correlation(), 1.0e-12);
        assertEquals(0.0, result.tailArea(), 0.0);
        assertEquals(0.0, result.predictionRange(), 1.0e-12);
        assertEquals(11.0, result.prediction(), 1.0e-12);
    }

    @Test
    void predictionIntervalIsCenteredOnTheRegressionPrediction() {
        Program7Examples.Example example = Program7Examples.forTest(1);
        RegressionResult result = RegressionAnalysis.analyze(
                example.x(), example.y(), example.estimatedX());

        assertEquals(result.predictionRange(),
                result.upperPredictionInterval() - result.prediction(), 1.0e-10);
        assertEquals(result.predictionRange(),
                result.prediction() - result.lowerPredictionInterval(), 1.0e-10);
    }

    @Test
    void rejectsInvalidOrInsufficientData() {
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 2}, new double[] {2, 3}, 4));
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 2, 3}, new double[] {2, 3}, 4));
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 1, 1}, new double[] {2, 3, 4}, 4));
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 2, 3}, new double[] {4, 4, 4}, 5));
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 2, Double.NaN}, new double[] {2, 3, 4}, 5));
        assertThrows(IllegalArgumentException.class,
                () -> RegressionAnalysis.analyze(new double[] {1, 2, 3}, new double[] {2, 3, 4}, Double.NaN));
    }

    @Test
    void jenkinsModePrintsAllFourReportsAndTheRequiredMetrics() {
        String report = runApp(new String[] {"--jenkins"}, "").stdout;
        assertEquals(4, report.lines().filter(line -> line.startsWith("=== Test ")).count());
        assertTrue(report.contains("horas de 2a, 3a, 5a y 6a"));
        assertFalse(report.contains("pendientes"));
        assertTrue(report.contains("r(x,y) = "));
        assertTrue(report.contains("Área de cola = "));
        assertTrue(report.contains("β0 = "));
        assertTrue(report.contains("β1 = "));
        assertTrue(report.contains("Predicción y_k = "));
        assertTrue(report.contains("UPI (70%) = "));
        assertTrue(report.contains("LPI (70%) = "));
        assertFalse(report.contains("NaN"));
    }

    @Test
    void interactiveModeReadsPairsAndPrintsThePrediction() {
        CapturedOutput output = runApp(
                new String[0], "3\n1\n3\n2\n5\n3\n7\n4\n");

        assertTrue(output.stdout.contains("r(x,y) = 1.000000000"));
        assertTrue(output.stdout.contains("Predicción y_k = 9.000000000"));
        assertTrue(output.stdout.contains("UPI (70%) = 9.000000000"));
        assertEquals("", output.stderr);
    }

    private void assertMatchesReference(
            int testNumber,
            double expectedCorrelation,
            double expectedRSquared,
            double expectedTailArea,
            double expectedBeta0,
            double expectedBeta1,
            double expectedPrediction,
            double expectedRange,
            double expectedUpper,
            double expectedLower) {
        Program7Examples.Example example = Program7Examples.forTest(testNumber);
        RegressionResult result = RegressionAnalysis.analyze(
                example.x(), example.y(), example.estimatedX());

        assertEquals(expectedCorrelation, result.correlation(), 5.0e-9);
        assertEquals(expectedRSquared, result.coefficientOfDetermination(), 5.0e-9);
        assertEquals(expectedTailArea, result.tailArea(), 5.0e-9);
        assertEquals(expectedBeta0, result.beta0(), 5.0e-8);
        assertEquals(expectedBeta1, result.beta1(), 5.0e-9);
        assertEquals(expectedPrediction, result.prediction(), 5.0e-8);
        assertEquals(expectedRange, result.predictionRange(), 5.0e-8);
        assertEquals(expectedUpper, result.upperPredictionInterval(), 5.0e-8);
        assertEquals(expectedLower, result.lowerPredictionInterval(), 5.0e-8);
    }

    private CapturedOutput runApp(String[] args, String consoleInput) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        Locale originalLocale = Locale.getDefault();
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(stdout, true, StandardCharsets.UTF_8);
        PrintStream capturedErr = new PrintStream(stderr, true, StandardCharsets.UTF_8);

        try {
            System.setIn(new ByteArrayInputStream(consoleInput.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            System.setErr(capturedErr);
            App.main(args);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
            Locale.setDefault(originalLocale);
            capturedOut.close();
            capturedErr.close();
        }

        return new CapturedOutput(
                stdout.toString(StandardCharsets.UTF_8),
                stderr.toString(StandardCharsets.UTF_8));
    }

    private static final class CapturedOutput {
        private final String stdout;
        private final String stderr;

        private CapturedOutput(String stdout, String stderr) {
            this.stdout = stdout;
            this.stderr = stderr;
        }
    }
}

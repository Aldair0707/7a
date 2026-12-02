package com.mycompany.program7;

/** Calculates correlation, significance, linear regression, and a 70% prediction interval. */
public final class RegressionAnalysis {

    private RegressionAnalysis() {
    }

    /**
     * Analyzes historical (x,y) pairs and predicts y for the supplied x estimate.
     *
     * @param x historical independent-variable values
     * @param y historical dependent-variable values
     * @param estimatedX x value to predict
     * @return the regression and prediction results
     */
    public static RegressionResult analyze(double[] x, double[] y, double estimatedX) {
        validateInputs(x, y, estimatedX);

        int sampleSize = x.length;
        double averageX = mean(x);
        double averageY = mean(y);
        double sumSquaresX = 0.0;
        double sumSquaresY = 0.0;
        double sumProducts = 0.0;

        for (int index = 0; index < sampleSize; index++) {
            double deviationX = x[index] - averageX;
            double deviationY = y[index] - averageY;
            sumSquaresX += deviationX * deviationX;
            sumSquaresY += deviationY * deviationY;
            sumProducts += deviationX * deviationY;
        }

        double correlation = sumProducts / Math.sqrt(sumSquaresX * sumSquaresY);
        correlation = Math.max(-1.0, Math.min(1.0, correlation));
        double rSquared = correlation * correlation;
        double beta1 = sumProducts / sumSquaresX;
        double beta0 = averageY - beta1 * averageX;
        double prediction = beta0 + beta1 * estimatedX;

        int degreesOfFreedom = sampleSize - 2;
        double tailArea;
        double tStatistic;
        if (rSquared >= 1.0) {
            tStatistic = Double.POSITIVE_INFINITY;
            tailArea = 0.0;
        } else {
            tStatistic = Math.abs(correlation)
                    * Math.sqrt(degreesOfFreedom / (1.0 - rSquared));
            double area = StudentTDistribution.areaFromZero(tStatistic, degreesOfFreedom);
            tailArea = Math.max(0.0, 1.0 - 2.0 * area);
        }

        double residualSumSquares = 0.0;
        for (int index = 0; index < sampleSize; index++) {
            double residual = y[index] - beta0 - beta1 * x[index];
            residualSumSquares += residual * residual;
        }
        double standardDeviation = Math.sqrt(residualSumSquares / degreesOfFreedom);
        double tForSeventyPercent = StudentTDistribution.valueForArea(0.35, degreesOfFreedom);
        double predictionRange = tForSeventyPercent * standardDeviation
                * Math.sqrt(1.0 + 1.0 / sampleSize
                        + square(estimatedX - averageX) / sumSquaresX);

        return new RegressionResult(
                sampleSize,
                correlation,
                rSquared,
                tStatistic,
                tailArea,
                beta0,
                beta1,
                prediction,
                predictionRange,
                prediction + predictionRange,
                prediction - predictionRange);
    }

    private static void validateInputs(double[] x, double[] y, double estimatedX) {
        if (x == null || y == null || x.length != y.length || x.length < 3) {
            throw new IllegalArgumentException("Se requieren al menos tres pares x,y del mismo tamaño.");
        }
        if (!Double.isFinite(estimatedX)) {
            throw new IllegalArgumentException("La estimación x debe ser un valor finito.");
        }

        for (int index = 0; index < x.length; index++) {
            if (!Double.isFinite(x[index]) || !Double.isFinite(y[index])) {
                throw new IllegalArgumentException("Todos los valores x,y deben ser finitos.");
            }
        }

        if (sumSquaredDeviations(x) == 0.0) {
            throw new IllegalArgumentException("Los valores x deben tener variación.");
        }
        if (sumSquaredDeviations(y) == 0.0) {
            throw new IllegalArgumentException("Los valores y deben tener variación para calcular correlación.");
        }
    }

    private static double mean(double[] values) {
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }

    private static double sumSquaredDeviations(double[] values) {
        double average = mean(values);
        double sum = 0.0;
        for (double value : values) {
            sum += square(value - average);
        }
        return sum;
    }

    private static double square(double value) {
        return value * value;
    }
}

package com.mycompany.program7;

/** Numerical integration and inversion for the Student t distribution. */
final class StudentTDistribution {

    private static final int SIMPSON_INTERVALS = 10_000;
    private static final int MAX_SEARCH_ITERATIONS = 512;
    private static final double AREA_TOLERANCE = 1.0e-10;

    private StudentTDistribution() {
    }

    /** Returns the area under the t density from zero through {@code upperLimit}. */
    static double areaFromZero(double upperLimit, int degreesOfFreedom) {
        validateDegreesOfFreedom(degreesOfFreedom);
        if (!Double.isFinite(upperLimit) || upperLimit < 0.0) {
            throw new IllegalArgumentException("El valor t debe ser finito y no negativo.");
        }
        if (upperLimit == 0.0) {
            return 0.0;
        }

        double normalization = Math.exp(
                logGamma((degreesOfFreedom + 1.0) / 2.0)
                        - logGamma(degreesOfFreedom / 2.0)
                        - 0.5 * Math.log(degreesOfFreedom * Math.PI));
        double width = upperLimit / SIMPSON_INTERVALS;
        double weightedSum = density(0.0, degreesOfFreedom, normalization)
                + density(upperLimit, degreesOfFreedom, normalization);

        for (int index = 1; index < SIMPSON_INTERVALS; index++) {
            double t = index * width;
            weightedSum += (index % 2 == 0 ? 2.0 : 4.0)
                    * density(t, degreesOfFreedom, normalization);
        }
        return weightedSum * width / 3.0;
    }

    /** Finds t such that the area from zero to t equals {@code targetArea}. */
    static double valueForArea(double targetArea, int degreesOfFreedom) {
        validateDegreesOfFreedom(degreesOfFreedom);
        if (!Double.isFinite(targetArea) || targetArea < 0.0 || targetArea >= 0.5) {
            throw new IllegalArgumentException("El área debe estar en el intervalo [0, 0.5).");
        }
        if (targetArea == 0.0) {
            return 0.0;
        }

        double value = 1.0;
        double step = 0.5;
        int previousErrorSign = 0;

        for (int iteration = 0; iteration < MAX_SEARCH_ITERATIONS; iteration++) {
            double error = targetArea - areaFromZero(value, degreesOfFreedom);
            if (Math.abs(error) <= AREA_TOLERANCE) {
                return value;
            }

            int errorSign = error > 0.0 ? 1 : -1;
            if (previousErrorSign != 0 && errorSign != previousErrorSign) {
                step /= 2.0;
            }
            previousErrorSign = errorSign;

            double nextValue = value + errorSign * step;
            if (nextValue < 0.0) {
                nextValue = 0.0;
            }
            if (nextValue == value) {
                break;
            }
            value = nextValue;
        }

        throw new IllegalStateException("No convergió la búsqueda del valor t.");
    }

    private static double density(double value, int degreesOfFreedom, double normalization) {
        double scaledSquare = (value * value) / degreesOfFreedom;
        return normalization * Math.pow(1.0 + scaledSquare,
                -(degreesOfFreedom + 1.0) / 2.0);
    }

    private static void validateDegreesOfFreedom(int degreesOfFreedom) {
        if (degreesOfFreedom <= 0) {
            throw new IllegalArgumentException("Los grados de libertad deben ser positivos.");
        }
    }

    /** Lanczos approximation for log Gamma(z). */
    private static double logGamma(double value) {
        double[] coefficients = {
            676.5203681218851,
            -1259.1392167224028,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109526572012,
            9.9843695780195716e-6,
            1.5056327351493116e-7
        };

        double shifted = value - 1.0;
        double sum = 0.99999999999980993;
        for (int index = 0; index < coefficients.length; index++) {
            sum += coefficients[index] / (shifted + index + 1.0);
        }
        double t = shifted + coefficients.length - 0.5;
        return 0.5 * Math.log(2.0 * Math.PI)
                + (shifted + 0.5) * Math.log(t) - t + Math.log(sum);
    }
}

package com.mycompany.program7;

/** Computed regression, significance, and 70% prediction interval values. */
public record RegressionResult(
        int sampleSize,
        double correlation,
        double coefficientOfDetermination,
        double tStatistic,
        double tailArea,
        double beta0,
        double beta1,
        double prediction,
        double predictionRange,
        double upperPredictionInterval,
        double lowerPredictionInterval) {

    public String significanceInterpretation() {
        if (tailArea <= 0.05) {
            return "evidencia fuerte de una relación";
        }
        if (tailArea >= 0.20) {
            return "la relación puede deberse al azar";
        }
        return "evidencia no concluyente";
    }
}

package com.mycompany.program7;

/** Reference data for the PDF examples and the user's project-history estimates. */
final class Program7Examples {

    private static final double[] ESTIMATED_PROXY_SIZE = {
        130, 650, 99, 150, 128, 302, 95, 945, 368, 961
    };
    private static final double[] ACTUAL_ADDED_MODIFIED_SIZE = {
        186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601
    };
    private static final double[] ACTUAL_DEVELOPMENT_HOURS = {
        15.0, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2
    };

    /*
     * Personal history estimates for Programs 2a, 3a, 5a, and 6a.
     * Program 2a's proxy is assumed equal to its recorded 260 LOC because no
     * separate estimate is visible. Program 3a records 500 estimated LOC and
     * 512 actual LOC. Programs 5a and 6a use source LOC counted with the
     * workspace's logical-LOC counter and the 3a estimate/actual ratio.
     */
    private static final double[] PERSONAL_ESTIMATED_PROXY_SIZE = {
        260.0, 500.0, 227.0 * 500.0 / 512.0, 85.0 * 500.0 / 512.0
    };
    private static final double[] PERSONAL_ACTUAL_SIZE = {260.0, 512.0, 227.0, 85.0};

    /*
     * The 5a/6a time values are estimates: historical productivity from 2a/3a
     * plus the two additional hours the user recalled for each project.
     */
    private static final double HISTORICAL_PRODUCTIVITY = (260.0 + 512.0) / (8.5 + 13.0);
    private static final double[] PERSONAL_ESTIMATED_HOURS = {
        8.5,
        13.0,
        227.0 / HISTORICAL_PRODUCTIVITY + 2.0,
        85.0 / HISTORICAL_PRODUCTIVITY + 2.0
    };
    private static final double PROGRAM_7_ESTIMATED_PROXY_SIZE = 221.0;

    private Program7Examples() {
    }

    static Example forTest(int testNumber) {
        return switch (testNumber) {
            case 1 -> new Example(
                    "Test 1: tamaño proxy estimado frente a tamaño real añadido y modificado",
                    ESTIMATED_PROXY_SIZE,
                    ACTUAL_ADDED_MODIFIED_SIZE,
                    386.0);
            case 2 -> new Example(
                    "Test 2: tamaño proxy estimado frente a horas reales de desarrollo",
                    ESTIMATED_PROXY_SIZE,
                    ACTUAL_DEVELOPMENT_HOURS,
                    386.0);
            case 3 -> new Example(
                    "Test 3: tamaño proxy estimado frente a tamaño real de 2a, 3a, 5a y 6a",
                    PERSONAL_ESTIMATED_PROXY_SIZE,
                    PERSONAL_ACTUAL_SIZE,
                    PROGRAM_7_ESTIMATED_PROXY_SIZE);
            case 4 -> new Example(
                    "Test 4: tamaño proxy estimado frente a horas de 2a, 3a, 5a y 6a (5a/6a estimadas)",
                    PERSONAL_ESTIMATED_PROXY_SIZE,
                    PERSONAL_ESTIMATED_HOURS,
                    PROGRAM_7_ESTIMATED_PROXY_SIZE);
            default -> throw new IllegalArgumentException("El número de prueba debe estar entre 1 y 4.");
        };
    }

    record Example(String description, double[] x, double[] y, double estimatedX) {
        Example {
            x = x.clone();
            y = y.clone();
        }

        @Override
        public double[] x() {
            return x.clone();
        }

        @Override
        public double[] y() {
            return y.clone();
        }
    }
}

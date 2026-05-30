package dev.hollowforge.world.generation;

import java.util.Random;

/**
 * Implementación de ruido Perlin para la generación procedural del terreno.
 * Proporciona ruido 2D suave y funciones FBM (Fractional Brownian Motion)
 * para crear paisajes naturales realistas.
 */
public final class Noise {

    /** Tabla de permutación para el algoritmo de ruido */
    private final int[] perm;

    /**
     * Inicializa el generador de ruido con una semilla.
     * Construye la tabla de permutación mezclando los valores 0-255.
     * @param seed semilla para la generación de ruido
     */
    public Noise(long seed) {
        this.perm = new int[512];
        // Tabla base con valores 0-255
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) {
            p[i] = i;
        }
        // Mezcla la tabla usando Fisher-Yates con la semilla
        Random rng = new Random(seed);
        for (int i = 255; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = p[i];
            p[i] = p[j];
            p[j] = tmp;
        }
        // Duplica la tabla para evitar desbordamientos
        for (int i = 0; i < 512; i++) {
            perm[i] = p[i & 255];
        }
    }

    /**
     * Genera un valor de ruido Perlin para las coordenadas (x, y).
     * @param x coordenada X
     * @param y coordenada Y
     * @return valor de ruido entre -1 y 1
     */
    public double noise2d(double x, double y) {
        // Determina la celda de la cuadrícula
        int xi = floor(x) & 255;
        int yi = floor(y) & 255;

        // Posición relativa dentro de la celda
        double xf = x - floor(x);
        double yf = y - floor(y);

        // Curva de interpolación suave
        double u = fade(xf);
        double v = fade(yf);

        // Índices de las esquinas de la celda
        int aa = perm[perm[xi] + yi];
        int ab = perm[perm[xi] + yi + 1];
        int ba = perm[perm[xi + 1] + yi];
        int bb = perm[perm[xi + 1] + yi + 1];

        // Interpolación entre las cuatro esquinas
        double x1 = lerp(grad(aa, xf, yf), grad(ba, xf - 1, yf), u);
        double x2 = lerp(grad(ab, xf, yf - 1), grad(bb, xf - 1, yf - 1), u);

        return lerp(x1, x2, v);
    }

    /**
     * Ruido fraccional Browniano (FBM): acumula múltiples octavas de ruido
     * para crear detalles más complejos y naturales.
     * @param x coordenada X
     * @param y coordenada Y
     * @param octaves número de octavas
     * @param lacunarity factor de escala entre octavas
     * @param gain factor de amplitud entre octavas
     * @return valor normalizado entre 0 y 1
     */
    public double fbm(double x, double y, int octaves, double lacunarity, double gain) {
        double value = 0;
        double amplitude = 1;
        double frequency = 1;
        double maxValue = 0;

        // Acumula cada octava de ruido
        for (int i = 0; i < octaves; i++) {
            value += amplitude * noise2d(x * frequency, y * frequency);
            maxValue += amplitude;
            amplitude *= gain;
            frequency *= lacunarity;
        }

        // Normaliza el resultado
        return value / maxValue;
    }

    /** Función suelo (floor) que maneja correctamente números negativos */
    private static int floor(double x) {
        return x >= 0 ? (int) x : (int) x - 1;
    }

    /** Curva de interpolación suave (quintic fade) */
    private static double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    /** Interpolación lineal entre a y b */
    private static double lerp(double a, double b, double t) {
        return a + t * (b - a);
    }

    /** Función de gradiente para el algoritmo Perlin */
    private static double grad(int hash, double x, double y) {
        return switch (hash & 3) {
            case 0 -> x + y;
            case 1 -> -x + y;
            case 2 -> x - y;
            case 3 -> -x - y;
            default -> 0;
        };
    }
}

package com.zelo.prestadores;

/** Distância entre dois pontos da Terra (latitude/longitude em graus) pela fórmula de Haversine (RF07). */
public final class Haversine {

    public static final double RAIO_TERRA_KM = 6371.0;

    private Haversine() {
    }

    /** Distância em quilômetros entre (lat1, lon1) e (lat2, lon2). */
    public static double distanciaKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}

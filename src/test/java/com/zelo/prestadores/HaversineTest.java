package com.zelo.prestadores;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HaversineTest {

    @Test
    void mesmoPontoTemDistanciaZero() {
        assertEquals(0.0, Haversine.distanciaKm(-6.0010, -40.2960, -6.0010, -40.2960), 1e-9);
    }

    @Test
    void umGrauDeLatitudeSaoCercaDe111Km() {
        assertEquals(111.19, Haversine.distanciaKm(0, 0, 1, 0), 0.01);
    }

    @Test
    void distanciaEhSimetrica() {
        double ida = Haversine.distanciaKm(-3.7319, -38.5267, -5.1950, -40.4440);
        double volta = Haversine.distanciaKm(-5.1950, -40.4440, -3.7319, -38.5267);
        assertEquals(ida, volta, 1e-9);
    }

    @Test
    void reproduzDistanciasEsperadasDaSecao33() {
        double lat = -6.0010;
        double lon = -40.2960;
        assertEquals(0.8, Haversine.distanciaKm(lat, lon, -5.9938, -40.2960), 0.05);
        assertEquals(2.0, Haversine.distanciaKm(lat, lon, -6.0010, -40.2779), 0.05);
        assertEquals(4.3, Haversine.distanciaKm(lat, lon, -6.0397, -40.2960), 0.05);
        assertEquals(27.9, Haversine.distanciaKm(lat, lon, -6.0010, -40.0437), 0.05);
    }
}

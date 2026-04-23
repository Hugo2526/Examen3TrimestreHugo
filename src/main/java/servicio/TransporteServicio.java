package servicio;

import modelo.TipoAbono;
import modelo.Viaje;
import modelo.Viajero;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TransporteServicio {
    private final List<Viajero> viajeros;
    private final List<Viaje> viajes;

    public TransporteServicio(List<Viajero> viajeros, List<Viaje> viajes) {
        this.viajeros = viajeros;
        this.viajes = viajes;
    }

    /**
     * Busca un viajero en la lista por su DNI.
     * @throws RuntimeException si no existe ningún viajero con ese DNI.
     */
    public Viajero buscarViajero(String dni) {
        return viajeros.stream()
                .filter(v -> v.getDni().equals(dni))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Viajero no encontrado: " + dni));
    }

    // ... métodos de consulta de Streams

    /* Consulta 1 — Viajes de una línea concreta ordenados por hora */
    public List<Viaje> getViajesPorLinea(String linea){
        return viajes.stream()
                .filter(viaje -> viaje.getLineaTransporte().equals(linea))
                .sorted(Comparator.comparing(Viaje::getHoraViaje).reversed())
                .toList();
    }

    /* Consulta 2 — Viajeros con incidencias */
    public List<String> getViajerosConIncidencias(){
        return viajes.stream()
                .filter(Viaje::isIncidencia)
                .map(viaje -> viaje.getViajero().getNombre())
                .distinct()
                .sorted()
                .toList();
    }

    /* Consulta 3 — Primer viaje del día */
    public Optional<Viaje> getPrimerViaje(LocalDate fecha){
        return viajes.stream()
                .filter(viaje -> viaje.getFechaViaje().equals(fecha))
                .min(Comparator.comparing(Viaje::getFechaViaje));
    }

    /* Consulta 4 — Viajes largos */
    public List<Viaje> getViajesLargos(int minutos){
     return viajes.stream()
             .filter(viaje -> viaje.getDuracionMinutos() > minutos)
             .sorted(Comparator.comparing(Viaje::getDuracionMinutos).reversed())
             .toList();
    }

    /* Consulta 5 — Top 5 viajes más largos */

    public List<String> getTop5ViajesPorDuracion(){
        return viajes.stream()
                .sorted(Comparator.comparing(Viaje::getDuracionMinutos).reversed())
                .limit(5)
                .map(Viaje::toString)
                .toList();
    }

    /* Consulta 6 — Gasto total por viajero */
    public Map<String, Double> getGastoTotalPorViajero(){
        return viajes.stream()
                .collect(Collectors.groupingBy(viaje -> viaje.getViajero().getNombre(),
                        Collectors.summingDouble(Viaje::getPrecio)));
    }

    /* Consulta 7 — Duración media por línea */
    public Map<String, Double> getDuracionMediaPorLinea(){
        return viajes.stream()
                .collect(Collectors.groupingBy(Viaje::getLineaTransporte,
                        Collectors.averagingInt(Viaje::getDuracionMinutos)));
    }

    /* Consulta 8 — Número de viajes por mes */
    public Map<Integer, Long> getViajesPorMes(){
        return viajes.stream()
                .collect(Collectors.groupingBy(viaje -> viaje.getFechaViaje().getMonthValue(),
                        Collectors.counting()));
    }

    /* Consulta 9 — Municipios con incidencias */
    public Set<String> getMunicipiosConIncidencias(){
        return viajes.stream()
                .filter(Viaje::isIncidencia)
                .map(viaje -> viaje.getViajero().getMunicipio())
                .collect(Collectors.toSet());
    }

    /* Consulta 10 — Estadísticas de duración de viajes */
    public IntSummaryStatistics getEstadisticasDuracion(){
        return viajes.stream()
                .mapToInt(Viaje::getDuracionMinutos)
                .summaryStatistics();
    }

    /* Consulta 11 — Viajes gratuitos o de bajo coste */
    public List<String> getViajesBaratos(double precioMax){
        return viajes.stream()
                .filter(viaje -> viaje.getPrecio() <= precioMax)
                .sorted(Comparator.comparing(Viaje::getPrecio))
                .map(Viaje::toString)
                .toList();
    }

    /* Consulta 12 — Comprobar si todos los viajeros ANUALES superan 100 puntos */
    public boolean todosAnualesSuperanPuntos(int puntos){
        return viajeros.stream()
                .filter(viajero -> viajero.getTipoAbono() == TipoAbono.ANUAL)
                .allMatch(viajero -> viajero.getSaldoPuntos() > puntos);
    }

    /* Consulta 13 — Mostrar el gasto de los viajeros en un mes concreto */
    public Map<String, Double> getGastoPorViajeroEnMes(int mes){
        return viajes.stream()
                .filter(viaje -> viaje.getFechaViaje().getMonthValue() == mes)
                .collect(Collectors.groupingBy(viaje -> viaje.getViajero().getNombre(),
                        Collectors.summingDouble(Viaje::getPrecio)));
    }

    /* Consulta 14 — Línea con más incidencias */
    public Optional<String> getLineaConMasIncidencias(){
        return viajes.stream()
                .filter(Viaje::isIncidencia)
                .collect(Collectors.groupingBy(Viaje::getLineaTransporte, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }


}




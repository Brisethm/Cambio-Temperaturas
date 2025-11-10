package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import entidades.CambioTemperaturas;

public class CambioTemperaturasServicio {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/yyyy");

    public static List<CambioTemperaturas> getDatos(String rutaArchivo) {
        try {
            return Files.lines(Paths.get(rutaArchivo))
                    .skip(1)
                    .map(linea -> linea.split(","))
                    .map(t -> new CambioTemperaturas(
                    t[0], // Ciudad
                    LocalDate.parse(t[1], FORMATO_FECHA),
                    Double.parseDouble(t[2]) // Temperatura
            ))
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    public static List<String> getCiudades(List<CambioTemperaturas> datos) {
        return datos.stream()
                .map(CambioTemperaturas::getCiudad)
                .distinct()
                .sorted()
                .toList();
    }

    public static List<CambioTemperaturas> filtrar(List<CambioTemperaturas> datos,
            String ciudad, LocalDate desde, LocalDate hasta) {
        return datos.stream()
                .filter(item -> item.getCiudad().equals(ciudad)
                && !item.getFecha().isBefore(desde)
                && !item.getFecha().isAfter(hasta))
                .toList();
    }

    public static Map<LocalDate, Double> extraerDatosGrafica(List<CambioTemperaturas> datos) {
        return datos.stream()
                .collect(Collectors.toMap(
                        CambioTemperaturas::getFecha,
                        CambioTemperaturas::getTemperatura,
                        (a, b) -> b,
                        LinkedHashMap::new));
    }

    public static double getPromedio(List<Double> datos) {
        return datos.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);
    }

    public static double getDesviacionEstandar(List<Double> datos) {
        if (datos.isEmpty()) {
            return 0;
        }

        var promedio = getPromedio(datos);

        var promedioCuadrados = datos.stream()
                .mapToDouble(v -> Math.pow(v - promedio, 2))
                .average()
                .orElse(0);

        return Math.sqrt(promedioCuadrados);
    }

    public static double getMaximo(List<Double> datos) {
        return datos.stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0);
    }

    public static double getMinimo(List<Double> datos) {
        return datos.stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0);
    }

    public static double getMediana(List<Double> datos) {
        var ordenados = datos.stream().sorted().toList();
        int n = ordenados.size();
        return n == 0 ? 0
                : (n % 2 == 0)
                        ? (ordenados.get(n / 2) + ordenados.get(n / 2 - 1)) / 2
                        : ordenados.get(n / 2);
    }

    public static double getModa(List<Double> datos) {
        return datos.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(0.0);
    }

    public static Map<String, Double> temperaturasPorFecha(List<CambioTemperaturas> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .collect(Collectors.toMap(
                        CambioTemperaturas::getCiudad,
                        CambioTemperaturas::getTemperatura
                ));
    }

    public static String ciudadMasCaliente(Map<String, Double> datos) {
        return datos.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Sin datos");
    }

    public static String ciudadMasFria(Map<String, Double> datos) {
        return datos.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Sin datos");
    }

    public static Map<String, Double> getEstadisticas(List<CambioTemperaturas> datos,
            String ciudad, LocalDate desde, LocalDate hasta) {

        var filtrados = filtrar(datos, ciudad, desde, hasta);
        var valores = filtrados.stream()
                .map(CambioTemperaturas::getTemperatura)
                .toList();

        Map<String, Double> estadisticas = new LinkedHashMap<>();
        estadisticas.put("Promedio", getPromedio(valores));
        estadisticas.put("Desviación Estándar", getDesviacionEstandar(valores));
        estadisticas.put("Máximo", getMaximo(valores));
        estadisticas.put("Mínimo", getMinimo(valores));
        estadisticas.put("Mediana", getMediana(valores));
        estadisticas.put("Moda", getModa(valores));

        return estadisticas;
    }
}

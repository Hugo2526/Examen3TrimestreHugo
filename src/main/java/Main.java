import modelo.Viaje;
import modelo.Viajero;
import servicio.TransporteServicio;
import util.CsvLoader;

import java.io.IOException;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Scanner;


public class Main {

    public static void llamarMenu(){
        System.out.println("1. Viajes de una línea concreta ordenados por hora");
        System.out.println("2. Viajeros con incidencias");
        System.out.println("3. Primer viaje del día");
        System.out.println("4. Viajes largos");
        System.out.println("5. Top 5 viajes más largos");
        System.out.println("6. Gasto total por viajero");
        System.out.println("7. Duración media por línea");
        System.out.println("8. Número de viajes por mes");
        System.out.println("9. Municipios con incidencias");
        System.out.println("10. Estadísticas de duración de viajes");
        System.out.println("11. Viajes gratuitos o de bajo coste");
        System.out.println("12. Comprobar si todos los viajeros ANUALES superan 100 puntos");
        System.out.println("13. Mostrar el gasto de los viajeros en un mes concreto");
        System.out.println("14. Línea con más incidencias");
        System.out.println("15. Viajeros con abono OCASIONAL y gasto alto");
        System.out.println("16. Salir");
    }

    static void main() throws IOException {

        List<Viajero> viajeros = CsvLoader.cargarViajeros("src/main/resources/viajeros.csv");
        List<Viaje> viajes   = CsvLoader.cargarViajes("src/main/resources/viajes.csv", viajeros);

        TransporteServicio servicio = new TransporteServicio(viajeros, viajes);

        int opcion = 0;

        do {
            llamarMenu();
            try {
                Scanner sc = new Scanner(System.in);
                opcion = sc.nextInt();
                if (opcion >=1 && opcion <=16) {
                    switch (opcion) {
                        case 1:
                            String linea;
                            IO.println("Que linea quieres ver");
                            linea = sc.next();
                            servicio.getViajesPorLinea(linea).forEach(IO::println);
                            break;

                        case 2:
                            servicio.getViajerosConIncidencias().forEach(IO::println);
                            break;

                        case 3:
                            LocalDate fecha;
                            IO.println("De que fecha");
                            fecha = LocalDate.parse(sc.next());
                            servicio.getPrimerViaje(fecha).ifPresent(IO::println);
                            break;

                        case 4:
                            int minutos;
                            IO.println("Cuantos minutos minimo");
                            minutos = sc.nextInt();
                            servicio.getViajesLargos(minutos).forEach(IO::println);
                            break;

                        case 5:
                            servicio.getTop5ViajesPorDuracion().forEach(IO::println);
                            break;

                        case 6:
                            servicio.getGastoTotalPorViajero()
                                    .forEach((k, v) -> IO.println(k + ": " + v));
                            break;

                        case 7:
                            servicio.getDuracionMediaPorLinea()
                                    .forEach((k, v) -> IO.println(k + ": " + v));
                            break;

                        case 8:
                            servicio.getViajesPorMes()
                                    .forEach((k, v) -> IO.println(k + ": " + v));
                            break;

                        case 9:
                            servicio.getMunicipiosConIncidencias().forEach(IO::println);
                            break;

                        case 10:
                            IntSummaryStatistics stats = servicio.getEstadisticasDuracion();
                            System.out.println("Media: " + stats.getAverage());
                            System.out.println("Duracion minima: " + stats.getMin());
                            System.out.println("Duracion maxima: " + stats.getMax());
                            System.out.println("Suma total de minutos: " + stats.getSum());
                            break;

                        case 11:
                            double precio;
                            IO.println("Dime el precio maximo");
                            precio = sc.nextDouble();
                            servicio.getViajesBaratos(precio).forEach(IO::println);
                            break;

                        case 12:
                            int puntos;
                            IO.println("Dime cuantos puntos");
                            puntos = sc.nextInt();
                            IO.println(servicio.todosAnualesSuperanPuntos(puntos));
                            break;

                        case 13:
                            int mes;
                            System.out.println("Dime que mes (1-12)");
                            mes = sc.nextInt();
                            servicio.getGastoPorViajeroEnMes(mes)
                                    .forEach((k, v) -> IO.println(k + ": " + v));
                            break;

                        case 14:
                            servicio.getLineaConMasIncidencias().ifPresent(IO::println);
                            break;

                        case 15:
                            break;
                    }
                } else {
                    IO.println("Numero no valido");
                }
            } catch (InputMismatchException exc) {
                System.out.println("Opcion invalida");
            }
        }while (opcion != 16);

    }
}

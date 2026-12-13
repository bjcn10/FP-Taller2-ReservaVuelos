import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/*
 * Buenas tardes, este es un sistema de reserva de vuelos que permite a los usuarios ingresar sus datos, seleccionar el tipo de boleto, especificar la ruta y validar el equipaje según las restricciones establecidas. El sistema también maneja la disponibilidad de asientos y genera un código único para cada reserva confirmada.
 * Estimada Ingeniera me complace presentarle este proyecto que he desarrollado con el objetivo de demostrar mis habilidades en programación y mi comprensión de los conceptos fundamentales de la asignatura. He trabajado diligentemente para asegurarme de que el código sea claro, eficiente y funcional, cumpliendo con los requisitos establecidos.
 * Agradezco su tiempo y consideración al revisar mi trabajo. Estoy abierto a recibir comentarios
 * Sistema de reserva de vuelos
 * Universidad Tecnologica Empresarial de Guayaquil (UTEG)
 * Asignatura: Fundamentos de Programacion
 * Estudiante: Bryan Javier Castro Nieto
 * Docente: Grace Katiuska Vierti Guzman
 */
public class ReservaVuelos {

    // Aqui dejo todas las restricciones juntas para cambiarlas facil si hace falta
    static final int TOTAL_ASIENTOS = 120;          // aqui defino los asientos que tiene el avion
    static final int HORAS_MINIMAS = 24;            // aqui defino el minimo de horas antes de la salida
    static final int HORAS_MAXIMAS = 90 * 24;       // aqui defino el maximo de anticipacion: 90 dias
    static final int MAX_PIEZAS_MANO = 1;           // aqui defino las piezas permitidas de mano
    static final double MAX_PESO_MANO = 10.0;       // aqui defino los kg permitidos en la de mano
    static final int MAX_PIEZAS_DOC = 2;            // aqui defino las piezas permitidas documentadas
    static final double MAX_PESO_PIEZA_DOC = 23.0;  // aqui defino los kg permitidos por cada pieza documentada
    static final int MAX_DESTINOS = 3;              // aqui defino los destinos maximos en multidestino

    // Aqui defino el formato en que el usuario escribira la fecha
    static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Aqui guardo el estado de cada asiento: true significa que ya esta ocupado
    static boolean[] asientos = new boolean[TOTAL_ASIENTOS];
    static int asientosDisponibles = TOTAL_ASIENTOS;
    static int reservasHechas = 0;

    // Aqui creo un solo Scanner para leer todo lo que escriba el usuario
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        mostrarBienvenida();
        String continuar;

        // Aqui repito el proceso hasta que el usuario no quiera hacer mas reservas
        do {
            // Aqui reviso si ya no quedan asientos, porque no tiene sentido seguir
            if (asientosDisponibles == 0) {
                System.out.println("\nEl vuelo esta completo. No se aceptan mas reservas.");
                break;
            }
            procesarReserva();
            System.out.print("\nDesea realizar otra reserva? (S/N): ");
            continuar = sc.nextLine().trim().toUpperCase();
        } while (continuar.equals("S"));

        // Aqui muestro un resumen final de lo que paso
        System.out.println("\nReservas realizadas: " + reservasHechas
                + " | Asientos disponibles: " + asientosDisponibles);
        System.out.println("Gracias por utilizar el sistema de reserva de vuelos.");
    }

    // Aqui junto todos los pasos de una reserva, de principio a fin
    static void procesarReserva() {
        // Aqui pido los datos del pasajero
        System.out.println("\n--- DATOS DEL PASAJERO ---");
        String nombre = leerTexto("Nombre completo: ");
        String documento = leerTexto("Documento de identidad: ");
        int edad = leerEntero("Edad: ", 0, 120);
        String correo = leerCorreo();
        String telefono = leerTexto("Telefono: ");

        // Aqui pido la fecha y calculo cuantas horas faltan para el vuelo
        System.out.println("\n--- FECHA DEL VUELO ---");
        LocalDateTime fechaVuelo = leerFechaHora("Fecha y hora del vuelo (dd/MM/yyyy HH:mm): ");
        long horas = ChronoUnit.HOURS.between(LocalDateTime.now(), fechaVuelo);

        // Aqui rechazo la reserva si no cumple el minimo o se pasa del maximo de anticipacion
        if (!cumpleAnticipacion(horas)) {
            System.out.println("\nNo se puede realizar la reserva. Debe hacerse con minimo "
                    + HORAS_MINIMAS + " horas y maximo " + (HORAS_MAXIMAS / 24)
                    + " dias de anticipacion.");
            return;
        }

        // Aqui dejo que el pasajero elija su tipo de boleto y armo la ruta
        System.out.println("\n--- TIPO DE BOLETO Y RUTA ---");
        int tipo = leerTipoBoleto();
        String ruta = determinarRuta(tipo);

        // Aqui reviso el equipaje contra los limites permitidos
        System.out.println("\n--- EQUIPAJE ---");
        System.out.println("Limites: mano = " + MAX_PIEZAS_MANO + " pieza de hasta "
                + (int) MAX_PESO_MANO + " kg; documentado = maximo " + MAX_PIEZAS_DOC
                + " piezas de hasta " + (int) MAX_PESO_PIEZA_DOC + " kg cada una.");
        String errorEquipaje = validarEquipaje();
        if (errorEquipaje != null) {
            System.out.println("\nNo se puede realizar la reserva. " + errorEquipaje);
            return;
        }

        // Aqui verifico por ultima vez que todavia haya asientos libres
        if (asientosDisponibles <= 0) {
            System.out.println("\nNo hay asientos disponibles en este vuelo.");
            return;
        }

        // Aqui asigno el asiento, genero el codigo y confirmo, porque todo esta bien
        int numeroAsiento = asignarAsiento();
        String codigo = generarCodigo(numeroAsiento);
        reservasHechas++;
        mostrarConfirmacion(nombre, documento, edad, correo, telefono,
                fechaVuelo, tipo, ruta, numeroAsiento, codigo);
    }

    // Aqui reviso que las horas esten entre el minimo y el maximo permitido
    static boolean cumpleAnticipacion(long horas) {
        return horas >= HORAS_MINIMAS && horas <= HORAS_MAXIMAS;
    }

    // Aqui pido el equipaje y reviso cada pieza; si algo falla, devuelvo el motivo
    static String validarEquipaje() {
        // Aqui empiezo con el equipaje de mano: cantidad y peso
        int piezasMano = leerEntero("Equipaje de mano - cantidad de piezas: ", 0, 20);
        if (piezasMano > MAX_PIEZAS_MANO) {
            return "El equipaje de mano excede el limite de " + MAX_PIEZAS_MANO + " pieza.";
        }
        // Aqui recorro cada pieza de mano para revisar su peso
        for (int i = 1; i <= piezasMano; i++) {
            double peso = leerDecimal("  Peso de la pieza de mano " + i + " (kg): ");
            if (peso > MAX_PESO_MANO) {
                return "El equipaje de mano excede el limite de " + (int) MAX_PESO_MANO + " kg.";
            }
        }

        // Aqui sigo con el equipaje documentado
        int piezasDoc = leerEntero("Equipaje documentado - cantidad de piezas: ", 0, 20);
        if (piezasDoc > MAX_PIEZAS_DOC) {
            return "El equipaje documentado excede el limite de " + MAX_PIEZAS_DOC + " piezas.";
        }
        // Aqui reviso pieza por pieza, asi una maleta de 30 kg no se escapa aunque otra pese poco
        for (int i = 1; i <= piezasDoc; i++) {
            double peso = leerDecimal("  Peso de la pieza documentada " + i + " (kg): ");
            if (peso > MAX_PESO_PIEZA_DOC) {
                return "La pieza documentada " + i + " excede el limite de "
                        + (int) MAX_PESO_PIEZA_DOC + " kg.";
            }
        }
        // Aqui devuelvo null porque el equipaje esta bien
        return null;
    }

    // Aqui muestro las opciones de boleto y pido que elija una
    static int leerTipoBoleto() {
        System.out.println("1. Solo ida");
        System.out.println("2. Ida y vuelta");
        System.out.println("3. Multidestino (hasta " + MAX_DESTINOS + " destinos)");
        return leerEntero("Seleccione el tipo de boleto: ", 1, 3);
    }

    // Aqui armo la ruta del pasajero segun el tipo de boleto que eligio
    static String determinarRuta(int tipo) {
        String origen = leerTexto("Ciudad de origen: ");
        String ruta;
        // Aqui uso switch porque cada tipo de boleto arma la ruta de forma distinta
        switch (tipo) {
            case 1: // aqui armo la ruta de solo ida: origen y un destino
                ruta = origen + " - " + leerTexto("Ciudad de destino: ");
                break;
            case 2: // aqui armo la ruta de ida y vuelta: el pasajero regresa al origen
                String destino = leerTexto("Ciudad de destino: ");
                ruta = origen + " - " + destino + " - " + origen;
                break;
            default: // aqui armo el multidestino: pido varios destinos con un for
                int cantidad = leerEntero("Cantidad de destinos (1 a " + MAX_DESTINOS + "): ",
                        1, MAX_DESTINOS);
                ruta = origen;
                for (int i = 1; i <= cantidad; i++) {
                    ruta += " - " + leerTexto("Destino " + i + ": ");
                }
                break;
        }
        return ruta;
    }

    // Aqui convierto el numero del boleto en su nombre para mostrarlo en pantalla
    static String nombreTipo(int tipo) {
        if (tipo == 1) return "Solo ida";
        if (tipo == 2) return "Ida y vuelta";
        return "Multidestino";
    }

    // Aqui busco el primer asiento libre, lo marco como ocupado y resto la disponibilidad
    static int asignarAsiento() {
        int i = 0;
        while (asientos[i]) {
            i++;
        }
        asientos[i] = true;
        asientosDisponibles--;
        return i + 1;
    }

    // Aqui genero un codigo unico con el numero de reserva y el asiento
    static String generarCodigo(int numeroAsiento) {
        return String.format("RV-%04d-A%03d", reservasHechas + 1, numeroAsiento);
    }

    // Aqui muestro el mensaje de inicio con los datos generales del sistema
    static void mostrarBienvenida() {
        System.out.println("==========================================");
        System.out.println("      SISTEMA DE RESERVA DE VUELOS");
        System.out.println("==========================================");
        System.out.println("Vuelos disponibles: Guayaquil - Quito - Cuenca - Manta");
        System.out.println("Asientos por avion: " + TOTAL_ASIENTOS
                + " | Reserva minima: " + HORAS_MINIMAS + " horas antes");
    }

    // Aqui imprimo todos los detalles de la reserva ya confirmada
    static void mostrarConfirmacion(String nombre, String documento, int edad, String correo,
                                    String telefono, LocalDateTime fecha, int tipo, String ruta,
                                    int asiento, String codigo) {
        System.out.println("\n========== RESERVA CONFIRMADA ==========");
        System.out.println("Pasajero:           " + nombre);
        System.out.println("Documento:          " + documento);
        System.out.println("Edad:               " + edad);
        System.out.println("Correo:             " + correo);
        System.out.println("Telefono:           " + telefono);
        System.out.println("Fecha del vuelo:    " + fecha.format(FORMATO));
        System.out.println("Tipo de boleto:     " + nombreTipo(tipo));
        System.out.println("Ruta:               " + ruta);
        System.out.println("Asiento asignado:   " + asiento);
        System.out.println("Codigo de reserva:  " + codigo);
        System.out.println("Asientos restantes: " + asientosDisponibles);
        System.out.println("========================================");
    }

    // Aqui leo un texto y repito la pregunta mientras el usuario lo deje vacio
    static String leerTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("  El dato no puede estar vacio.");
            }
        } while (texto.isEmpty());
        return texto;
    }

    // Aqui reviso que el correo tenga arroba y punto; si no, lo vuelvo a pedir
    static String leerCorreo() {
        String correo = leerTexto("Correo electronico: ");
        while (!correo.contains("@") || !correo.contains(".")) {
            System.out.println("  Correo no valido.");
            correo = leerTexto("Correo electronico: ");
        }
        return correo;
    }

    // Aqui leo un entero y lo repito hasta que sea un numero dentro del rango
    static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            // Aqui uso try-catch para que el programa no se caiga si escriben letras
            try {
                int valor = Integer.parseInt(linea);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("  Ingrese un numero entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Debe ingresar un numero entero.");
            }
        }
    }

    // Aqui leo un peso en kg; acepto coma o punto y exijo que sea mayor que cero
    static double leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(linea);
                if (valor > 0) {
                    return valor;
                }
                System.out.println("  El peso debe ser mayor que 0.");
            } catch (NumberFormatException e) {
                System.out.println("  Debe ingresar un numero (ejemplo: 8.5).");
            }
        }
    }

    // Aqui leo la fecha y hora; si el formato esta mal, la vuelvo a pedir
    static LocalDateTime leerFechaHora(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                return LocalDateTime.parse(linea, FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Ejemplo: 20/12/2026 15:30");
            }
        }
    }
}

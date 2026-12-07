import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Estetica {
 
    // declaracion de constantes 
    static final double TASA_IVA = 0.16;
    static final double PRECIO_MANICURE = 150;
    static final double PRECIO_PEDICURE = 200;
    static final double PRECIO_CORTE_DAMA = 180;
    static final double PRECIO_CORTE_CABALLERO = 120;
    static final double PRECIO_CORTE_INFANTIL = 150;
  
    // llama al scanner para toda la clase
    static final Scanner sc = new Scanner(System.in);

    static final int MAX_SERVICIOS = 100;
    static int[] opcionesServicios = new int[MAX_SERVICIOS];
    static String[] nombresServicios = new String[MAX_SERVICIOS];
    static int[] cantidadesServicios = new int[MAX_SERVICIOS];
    static double[] importesServicios = new double[MAX_SERVICIOS];
    static int totalRegistros = 0;

    static final String ARCHIVO = "pedidos.txt";
    //Funciones
    //modulo precios 
    static double obtenerPrecio(int opcion, int tipoCorte) {
        switch (opcion) {
            case 1:
                return PRECIO_MANICURE;
            case 2:
                return PRECIO_PEDICURE;
            case 3:
                return (tipoCorte == 1) ? PRECIO_CORTE_DAMA 
                         : (tipoCorte == 2) ? PRECIO_CORTE_CABALLERO: PRECIO_CORTE_INFANTIL;
            default:
                return 0;
        }
    }
 
    //modulo Servicios 
    static String obtenerNombre(int opcion, int tipoCorte) {
        switch (opcion) {
            case 1:
                return "Manicure";
            case 2:
                return "Pedicure";
            case 3:
                return (tipoCorte == 1) ? "Corte de cabello (dama)" 
                         : (tipoCorte == 2) ? "Corte de cabello (caballero)" : "Corte de cabello (infantil)";
            default:
                return "Desconocido";
        }
    }
 
    // modulo descuento
    static double calcularDescuento(int totalManicures, double precioManicure) {
        return (totalManicures / 2) * precioManicure; 
    }
 
    static double calcularIVA(double base) {
        return base * TASA_IVA;
    }
 
    static double calcularTotal(double base, double iva) {
        return base + iva;
    }
 
    static int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(linea);
                if (valor < minimo) {
                    System.out.println("El valor debe ser al menos " + minimo + ".");
                } else if (valor > maximo) {
                    System.out.println("El valor debe ser como maximo " + maximo + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un numero entero valido.");
            }
        }
    }
 
    static String dinero(double valor) {
        return String.format("$%.2f", valor);
    }
 
    static double leerMonto(String mensaje, double minimo) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                double valor = Double.parseDouble(linea);
                if (valor < minimo) {
                    System.out.println("El monto no cubre el total (" + dinero(minimo) + ").");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un monto valido.");
            }
        }
    }
 
    // modulo telefono
    static String leerTelefono(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String tel = sc.nextLine().trim();
            if (tel.matches("\\d{10}")) {
                return tel;
            }
            System.out.println("Ingresa un telefono valido de 10 digitos (solo numeros).");
        }
    }
 
    // modulo fecha de atencion
    static boolean esBisiesto(int anio) {
        return (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0;
    }
 
    static int diasEnMes(int mes, int anio) {
        switch (mes) {
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            case 2:
                return esBisiesto(anio) ? 29 : 28;
            default:
                return 31;
        }
    }
 
    static String leerFecha(String titulo) {
        System.out.println(titulo);
        int anio = leerEntero("  Año (2026-2100): ", 2026, 2100);
        int mes = leerEntero("  Mes (1-12): ", 1, 12);
        int dia = leerEntero("  Dia: ", 1, diasEnMes(mes, anio));
        return String.format("%02d/%02d/%04d", dia, mes, anio);
    }

 static String leerTextoNoVacio(String mensaje) {
     while (true) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        if (!texto.isEmpty()) {
           return texto;
        }
        System.out.println("Este dato no puede estar vacio.");
     }
 }
 
 static int[] crearIndice() {
    int[] orden = new int[totalRegistros];
    for (int i = 0; i < totalRegistros; i++) {
        orden[i] = i;
    }
    return orden;
 }

 static String listarServicios(int[] orden) {
     if (orden.length == 0) {
         return "Aun no hay servicios agregados.\n";
     }
     StringBuilder texto = new StringBuilder();
     for (int i = 0; i < orden.length; i++) {
         int k = orden[i];
         texto.append(String.format("%-30s x%-3d %10s%n",
                  nombresServicios[k], cantidadesServicios[k], dinero(importesServicios[k])));
     }
     return texto.toString();
 }
 
 static int buscadorServicios(String nombreBuscado) {
  for (int i = 0; i < totalRegistros; i++) {
      if (nombresServicios[i].equalsIgnoreCase(nombreBuscado)) {
        return i;
      }
  }
  return -1;
 }

 static String textoBusqueda(String nombreBuscado) {
    int pos = buscadorServicios(nombreBuscado);
    if (pos == -1) {
        return "No se se encontro el servicio \"" + nombreBuscado + "\".";
    }
    return "Encontrado: " + nombresServicios[pos] + " x" + cantidadesServicios[pos]
           + " = " + dinero(importesServicios[pos]);
 }

 static int[] indicesOrdenadosPorImporte() {
     int[] orden = crearIndice();
     for (int i = 0; i < totalRegistros - 1; i++) {
         for (int j = 0; j < totalRegistros- 1; j++) {
             if (importesServicios[orden[j]] > importesServicios[orden[j + 1]]) {
                int aux = orden[j];
                orden[j] = orden[j + 1];
                orden[j + 1] = aux;
             }
         }
     }
     return orden;
 }
 
 static boolean guardarPedido(String cliente, String telefono, String fecha, double total) {
        try (PrintWriter salida = new PrintWriter(new FileWriter(ARCHIVO, true))) {
            salida.println(/*Cliente*/ cliente + "," /*Tel*/ + telefono + "," /*Fecha*/ + fecha);
            salida.print(listarServicios(crearIndice()));
            salida.println(/*TOTAL*/ dinero(total));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    static String leerArchivo() {
        File archivo = new File(ARCHIVO);
        if (!archivo.exists()) {
            return "Aun no hay pedidos guardados.";
        }
        StringBuilder texto = new StringBuilder();
        try (Scanner lector = new Scanner(archivo)) {
            while (lector.hasNextLine()) {
                texto.append(lector.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "No se pudo abrir el archivo.";
        }
        return texto.toString();
    }
 
    static void mostrarMenuConsultas() {
        System.out.println();
        System.out.println("--- CONSULTAS DEL PEDIDO ---");
        System.out.println("1. Consultar servicios agregados");
        System.out.println("2. Buscar un servicio por nombre");
        System.out.println("3. Ver servicios ordenados por importe");
        System.out.println("4. Ver pedidos guardados (archivo)");
        System.out.println("0. Continuar al pago");
    }

    static String procesarConsulta(int opcion) {
        switch (opcion) {
            case 1:
                return listarServicios(crearIndice()).trim();
            case 2:
                return textoBusqueda(
                         leerTextoNoVacio("Nombre del servicio (ej. Manicure, Pedicure, Corte de cabello (dama)): "));
            case 3:
                return "--- De menor a mayor importe ---\n" + listarServicios(indicesOrdenadosPorImporte()).trim();
            case 4:
                return leerArchivo().trim();
            default:
                return "Continuamos con el pago.";
        }
    }

    static void menuConsultas() {
        int opcion;
        do {
            mostrarMenuConsultas();
            opcion = leerEntero("Elige una opcion: ", 0, 4);
            System.out.println(procesarConsulta(opcion));
        } while (opcion != 0);
    }

    static boolean isInt(String n) {
        try {  
            Double.parseDouble(n);  
            System.out.println("El nombre no puede ser numeros");
            return true;
        } catch(NumberFormatException e){  
            return false;  
        }  
    }
 
    public static void main(String[] args) {
        String nombreCliente;
        String telefono;
        String fechaAtencion;
        double subtotal = 0;
        int totalManicures = 0;
        int totalProductos =0;
        StringBuilder detalle = new StringBuilder();

        boolean hayUltimo = false;
        double ultimoImporte = 0;
        int ultimaCantidad = 0;
        boolean ultimoEraManicure = false;
        int largoAntes = 0;
     
        System.out.println("===== BarWomen =====");
        System.out.println("Bienvenid@ a BarWomen");
        System.out.println("PROMOCION: Manicure 2x1");
 
        do {
            System.out.println("Dame tu nombre: ");
                nombreCliente = sc.nextLine().trim();
                if(nombreCliente.length() < 3) {
                    System.out.println("El nombre debe tener mínimo 3 letras, solo caracteres");
                } else if (!nombreCliente.matches("[\\p{L} ]+")){
                    System.out.println("El nombre puede tener espacios y letras, intentalo de nuevo");
                }
        } while (nombreCliente.length() < 3 || !nombreCliente.matches("[\\p{L} ]+")); 

        telefono = leerTelefono("Ingresa tu telefono (10 digitos): ");
        fechaAtencion = leerFecha("Fecha de la atencion:");
        
 
        // Menu de servicios (Sayid)
        String continuar = "S";
        do {
            System.out.println();
            System.out.println("--- MENU DE SERVICIOS ---");
            System.out.println("1. Manicure (2x1) " + dinero(PRECIO_MANICURE));
            System.out.println("2. Pedicure       " + dinero(PRECIO_PEDICURE));
            System.out.println("3. Corte de cabello desde " + dinero(PRECIO_CORTE_CABALLERO));
            System.out.println("0. Deshacer Ultimo Servicio");
            int opcion = leerEntero("Elige una opcion: ", 0, 3);
            
            if (opcion == 0) {
                if (!hayUltimo) {
                    System.out.println("No hay servicio para deshacer.");
                } else {
                    subtotal -= ultimoImporte;
                    totalProductos -= ultimaCantidad;
                    if (ultimoEraManicure) {
                        totalManicures -= ultimaCantidad;
                    }
                    detalle.setLength(largoAntes); // borra la ultima linea del detalle
                    hayUltimo = false;

                 if (totalRegistros > 0) {
                     totalRegistros--;
                    }
                    System.out.println("Se elimino el ultimo servicio.");
                }
                continue;
            }
            int tipoCorte = 0;
               if (opcion ==3) {
                   System.out.println(" 1. Dama    "+ dinero(PRECIO_CORTE_DAMA));
                   System.out.println(" 2. Caballero "+ dinero(PRECIO_CORTE_CABALLERO));
                   System.out.println(" 3. Infantil  "+ dinero(PRECIO_CORTE_INFANTIL));
                   tipoCorte = leerEntero("Tipo de corte: ", 1, 3);
                }
                int cantidad = leerEntero("Cantidad: ", 1, Integer.MAX_VALUE);
                if (cantidad == 0) {
                continue;
                }
                     
            double precioUnit = obtenerPrecio(opcion, tipoCorte);
            double importe = precioUnit * cantidad;
            subtotal += importe;
            totalProductos += cantidad;

            largoAntes = detalle.length();
            detalle.append(String.format("%-30s x%-3d %10s%n",
                    obtenerNombre(opcion, tipoCorte), cantidad, dinero(importe)));
            ultimoImporte = importe;
            ultimaCantidad = cantidad;
            ultimoEraManicure = (opcion == 1);
            hayUltimo = true;
         
            if (totalRegistros < MAX_SERVICIOS) {
               opcionesServicios[totalRegistros] = opcion;
               nombresServicios[totalRegistros] = obtenerNombre(opcion, tipoCorte);
               cantidadesServicios[totalRegistros] = cantidad;
               importesServicios[totalRegistros] = importe;
               totalRegistros++;
            }
            if (opcion == 1) {
                totalManicures += cantidad;
            }
 
            System.out.println("Agregado: " + obtenerNombre(opcion, tipoCorte)
                    + " x" + cantidad + " = " + dinero(importe));
         
            String si = "S";
            String no = "N";
            do {
                System.out.print("Desea agregar otro servicio? (S/N): ");
                continuar = sc.nextLine().trim().toUpperCase();
            } while (!continuar.equals(si) && !continuar.equals(no));
         
        } while (!continuar.equals("N"));

         menuConsultas();
 
        double descuento = calcularDescuento(totalManicures, PRECIO_MANICURE);
        double baseGravable = subtotal - descuento;
        double iva = calcularIVA(baseGravable);
        double total = calcularTotal(baseGravable, iva);
 
        // ===== Metodo de pago =====
        System.out.println();
        System.out.println("Total a pagar: " + dinero(total));
        System.out.println("1. Efectivo");
        System.out.println("2. Tarjeta");
        int metodoPago = leerEntero("Metodo de pago: ", 1, 2);
 
        double pagoCon = total;
        double cambio = 0;
        if (metodoPago == 1) {
            pagoCon = leerMonto("Efectivo recibido: ", total);
            cambio = pagoCon - total;
        }
     
        // ===== Ticket =====
        System.out.println();
        System.out.println("========== TICKET BARWOMEN =========");
        System.out.println("Cliente: " + nombreCliente);
        System.out.println("Telefono: " + telefono);
        System.out.println("Fecha de atencion: " + fechaAtencion);
        System.out.println("Subtotal:             " + dinero(subtotal));
        System.out.println("Descuento: -" + dinero(descuento));
        System.out.println("Subtotal c/descuento: " + dinero(baseGravable));
        System.out.println("----Detalle----");
        System.out.println(detalle);
        System.out.println("Total de servicios: " + totalProductos);
        System.out.println("---------------");
        System.out.println("IVA (16%):            " + dinero(iva));
        System.out.println("TOTAL:                " + dinero(total));
        if (metodoPago == 1) {
            System.out.println("Metodo de pago:       Efectivo");
            System.out.println("Efectivo recibido:    " + dinero(pagoCon));
            System.out.println("Cambio:               " + dinero(cambio));
        } else {
            System.out.println("Metodo de pago:       Tarjeta");
        }
        System.out.println("====================================");
        System.out.println("Gracias por su visita, " + nombreCliente + "!");

        System.out.println(guardarPedido(nombreCliente, telefono, fechaAtencion, total)
                ?"pedido guardado en " + ARCHIVO : "No se pudo guardar el pedido.");
        System.out.println("--- PEDIDOS GUARDADOS ---");
        System.out.println(leerArchivo());
    }
}

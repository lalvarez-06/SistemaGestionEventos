/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author isaia
 */
public class GestorArchivos {
    
    private static final String RUTA_DATOS = "datos_sistema.txt";//Creamos archivo
    private static final String SEP = "\\|";
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    //Archivo txt donde se guardan los datos
    public static void guardarDatos(GestorSistema gestor) throws IOException {
        if (gestor == null){
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(RUTA_DATOS), StandardCharsets.UTF_8))) {

            // Guardar Proveedores y sus Servicios
            for (Proveedor p : gestor.getProveedores()) {
                bw.write(String.join("|",
                        "PROVEEDOR",
                        limpiar(p.getCodigo()),
                        limpiar(p.getNombre()),
                        limpiar(p.getTelefono()),
                        limpiar(p.getCorreo()),
                        String.valueOf(p.isActivo())
                ));
                bw.newLine();

                for (Servicio s : p.getServicios()) {
                    bw.write(String.join("|",
                            "SERVICIO",
                            limpiar(p.getCodigo()),
                            limpiar(s.getCodigo()),
                            limpiar(s.getDescripcion()),
                            s.getCategoria().name(),
                            String.format(Locale.US, "%.2f", s.getCostoUnitario()),
                            s.getUnidadCobro().name(),
                            String.valueOf(s.isActivo())
                    ));
                    bw.newLine();
                }
            }

            // Guardar Eventos y sus Líneas
            for (Evento e : gestor.getEventos()) {
                bw.write(String.join("|",
                        "EVENTO",
                        limpiar(e.getCodigo()),
                        limpiar(e.getNombre()),
                        limpiar(e.getNombreCliente()),
                        limpiar(e.getContactoCliente()),
                        e.getTipoEvento().name(),
                        e.getFechaHoraInicio().format(FMT_FECHA_HORA),
                        String.valueOf(e.getHorasDuracion()),
                        limpiar(e.getLugar()),
                        String.valueOf(e.getCantidadInvitados()),
                        e.getEstado().name()
                ));
                bw.newLine();

                for (LineaEvento l : e.getLineas()) {
                    bw.write(String.join("|",
                            "LINEA",
                            limpiar(e.getCodigo()),
                            limpiar(l.getCodigoServicio()),
                            limpiar(l.getNombreProveedor()),
                            limpiar(l.getDescripcion()),
                            l.getUnidadCobro().name(),
                            String.format(Locale.US, "%.2f", l.getCostoUnitario()),
                            String.valueOf(l.getCantidad())
                    ));
                    bw.newLine();
                }
            }
        }
    }
    
    public static void cargarDatos(GestorSistema gestor) throws Exception {
        if (gestor == null){
            return;
        }

        File archivo = new File(RUTA_DATOS);
        if (!archivo.exists()) {
            gestor.datosPrecargados();
            guardarDatos(gestor);
            return;
        }

        List<Proveedor> proveedores = new ArrayList<>();
        List<Evento> eventos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            int numLinea = 0;

            while ((linea = br.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()){
                    continue;
                } 

                String[] partes = linea.split(SEP, -1);
                String tipo = partes[0];

                switch (tipo) {
                    case "PROVEEDOR":
                        Proveedor p = new Proveedor(
                                partes[1],
                                partes[2],
                                partes[3],
                                partes[4],
                                Boolean.parseBoolean(partes[5])
                        );
                        proveedores.add(p);
                        break;

                    case "SERVICIO":
                        String codProv = partes[1];
                        Servicio s = new Servicio(
                                partes[2],
                                partes[3],
                                CategoriaServicio.valueOf(partes[4]),
                                Double.parseDouble(partes[5]),
                                UnidadCobro.valueOf(partes[6]),
                                Boolean.parseBoolean(partes[7])
                        );
                        Proveedor provDueño = buscarProveedor(proveedores, codProv);
                        if (provDueño != null) {
                            provDueño.agregarServicio(s);
                        }
                        break;

                    case "EVENTO":
                        Evento ev = new Evento(
                                partes[1],
                                partes[2],
                                partes[3],
                                partes[4],
                                TipoEvento.valueOf(partes[5]),
                                LocalDateTime.parse(partes[6], FMT_FECHA_HORA),
                                Integer.parseInt(partes[7]),
                                partes[8],
                                Integer.parseInt(partes[9]),
                                EstadoEvento.valueOf(partes[10])
                        );
                        eventos.add(ev);
                        break;

                    case "LINEA":
                        String codEv = partes[1];
                        LineaEvento le = new LineaEvento(
                                partes[2],
                                partes[3],
                                partes[4],
                                UnidadCobro.valueOf(partes[5]),
                                Double.parseDouble(partes[6]),
                                Integer.parseInt(partes[7])
                        );
                        Evento evDueño = buscarEvento(eventos, codEv);
                        if (evDueño != null) {
                            evDueño.getLineas().add(le);
                        }
                        break;

                    default:
                        throw new Exception("Registro desconocido en la línea " + numLinea);
                }
            }

            gestor.setDatos(proveedores, eventos);

            // Si el archivo estaba vacío, cargar datos iniciales
            if (proveedores.isEmpty() && eventos.isEmpty()) {
                gestor.datosPrecargados();
                guardarDatos(gestor);
            }

        } catch (Exception ex) {
            throw new Exception("Error al leer el archivo de datos: " + ex.getMessage(), ex);
        }
    }
    
    
    //Generacion de cotizacion en txt
    public static void generarCotizacionTxt(Evento evento, File archivoDestino, 
            String numeroCotizacion) throws Exception {
        if (evento == null) {
            throw new IllegalArgumentException("No se seleccionó ningún evento.");
        }
        if (!evento.tieneServicios()) {
            throw new IllegalArgumentException("No se puede cotizar un evento sin servicios agregados.");
        }
        if (archivoDestino == null) {
            throw new IllegalArgumentException("Debe seleccionar una ruta válida para guardar la cotización.");
        }

        String codigoCot = (numeroCotizacion == null || numeroCotizacion.isBlank())
                ? "COT-" + LocalDate.now().getYear() + "-" + evento.getCodigo()
                : numeroCotizacion;

        String fechaEmision = LocalDate.now().format(FMT_FECHA);
        String fechaEvento = (evento.getFechaHoraInicio() != null)
                ? evento.getFechaHoraInicio().format(FMT_FECHA_HORA)
                : "N/D";

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivoDestino), StandardCharsets.UTF_8))) {

            bw.write("EVENTOS Y MAS, S. DE R.L.");
            bw.newLine();
            bw.write("Cotizacion No. " + codigoCot);
            bw.newLine();
            bw.write("Fecha de emision: " + fechaEmision);
            bw.newLine();
            bw.write("==========================================================================================");
            bw.newLine();
            bw.write(String.format("Cliente  : %s", evento.getNombreCliente()));
            bw.newLine();
            bw.write(String.format("Contacto : %s", evento.getContactoCliente()));
            bw.newLine();
            bw.write(String.format("Evento   : %s (%s)", evento.getNombre(), evento.getTipoEvento()));
            bw.newLine();
            bw.write(String.format("Fecha    : %s   |   Duracion: %d horas", fechaEvento, evento.getHorasDuracion()));
            bw.newLine();
            bw.write(String.format("Lugar    : %s   |   Invitados: %d", evento.getLugar(), evento.getCantidadInvitados()));
            bw.newLine();
            bw.write("==========================================================================================");
            bw.newLine();

            // Encabezado de tabla alineado para Bloc de notas
            bw.write(String.format(Locale.US, "%-28s %-20s %-13s %10s %6s %12s",
                    "DESCRIPCION", "PROVEEDOR", "UNIDAD", "C/U", "CANT", "SUBTOTAL"));
            bw.newLine();
            bw.write("==========================================================================================");
            bw.newLine();

            for (LineaEvento l : evento.getLineas()) {
                int cantMostrar = (l.getUnidadCobro() == UnidadCobro.POR_INVITADO)
                        ? evento.getCantidadInvitados()
                        : (l.getUnidadCobro() == UnidadCobro.POR_HORA ? evento.getHorasDuracion() 
                        : l.getCantidad());

                double subLinea = l.calcularSubtotal(evento.getCantidadInvitados(), evento.getHorasDuracion());

                bw.write(String.format(Locale.US, "%-28s %-20s %-13s %10.2f %6d %12.2f",
                        recortar(l.getDescripcion(), 27),
                        recortar(l.getNombreProveedor(), 19),
                        recortar(l.getUnidadCobro().getEtiqueta(), 12),
                        l.getCostoUnitario(),
                        cantMostrar,
                        subLinea));
                bw.newLine();
            }

            bw.write("==========================================================================================");
            bw.newLine();
            bw.write(String.format(Locale.US, "%77s L %10.2f", "SUBTOTAL:", evento.calcularSubtotal()));
            bw.newLine();
            bw.write(String.format(Locale.US, "%77s L %10.2f", "ISV 15%:", evento.calcularISV()));
            bw.newLine();
            bw.write(String.format(Locale.US, "%77s L %10.2f", "TOTAL:", evento.calcularTotal()));
            bw.newLine();
            bw.write("==========================================================================================");
            bw.newLine();
            bw.write("Cotizacion valida por 15 dias. Se requiere 50% de anticipo para confirmar.");
            bw.newLine();
        }
    }
    
    //Metodos para verificar objetos y eliminar espacios
    private static Proveedor buscarProveedor(List<Proveedor> lista, String codigo){
        for (Proveedor p : lista) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }
    
    private static Evento buscarEvento(List<Evento> lista, String codigo) {
        for (Evento e : lista) {
            if (e.getCodigo().equalsIgnoreCase(codigo)) return e;
        }
        return null;
    }
    
    private static String limpiar(String texto){
        if (texto == null){
            return "";
        }
        return texto.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
    
    private static String recortar(String texto, int max){
        if (texto == null){
            return "";
        }
        return (texto.length() <= max) ? texto : texto.substring(0, max - 1) + ".";
    }

}

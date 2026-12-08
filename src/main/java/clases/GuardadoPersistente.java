/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author larar
 */
public class GuardadoPersistente {


    private static final Path carpeta = Paths.get("datos");
    private static final Path archivoProveedores = carpeta.resolve("proveedores.txt");
    private static final Path archivoServicios = carpeta.resolve("servicios.txt");
    private static final Path archivoEventos = carpeta.resolve("eventos.txt");
    private static final Path archivoLineas = carpeta.resolve("lineas.txt");

    public static boolean existenDatos() {
        return Files.exists(archivoProveedores) || Files.exists(archivoEventos);
    }

    public static void guardar(GestorSistema gestor) throws IOException {
        List<String> proveedores = new ArrayList<>();
        List<String> servicios = new ArrayList<>();
        for (Proveedor p : gestor.getProveedores()) {
            proveedores.add(unir(p.getCodigo(), p.getNombre(), p.getTelefono(), p.getCorreo(),
                    String.valueOf(p.isActivo())));
            for (Servicio s : p.getServicios()) {
                servicios.add(unir(p.getCodigo(), s.getCodigo(), s.getDescripcion(), s.getCategoria().name(),
                        String.valueOf(s.getCostoUnitario()), s.getUnidadCobro().name(),
                        String.valueOf(s.isActivo())));
            }
        }

        List<String> eventos = new ArrayList<>();
        List<String> lineas = new ArrayList<>();
        for (Evento e : gestor.getEventos()) {
            eventos.add(unir(e.getCodigo(), e.getNombre(), e.getNombreCliente(), e.getContactoCliente(),
                    e.getTipoEvento().name(), e.getFechaHoraInicio().toString(),
                    String.valueOf(e.getHorasDuracion()), e.getLugar(),
                    String.valueOf(e.getCantidadInvitados()), e.getEstado().name()));
            for (LineaEvento l : e.getLineas()) {
                lineas.add(unir(e.getCodigo(), l.getCodigoServicio(), l.getNombreProveedor(), l.getDescripcion(),
                        l.getUnidadCobro().name(), String.valueOf(l.getCostoUnitario()),
                        String.valueOf(l.getCantidad())));
            }
        }

        Files.createDirectories(carpeta);
        Files.write(archivoProveedores, proveedores, StandardCharsets.UTF_8);
        Files.write(archivoServicios, servicios, StandardCharsets.UTF_8);
        Files.write(archivoEventos, eventos, StandardCharsets.UTF_8);
        Files.write(archivoLineas, lineas, StandardCharsets.UTF_8);
    }

    public static void cargar(GestorSistema gestor) throws IOException {
        List<Proveedor> proveedores = new ArrayList<>();
        List<Evento> eventos = new ArrayList<>();

        try {
            for (String linea : leerLineas(archivoProveedores)) {
                String[] c = separar(linea, 5);
                proveedores.add(new Proveedor(c[0], c[1], c[2], c[3], Boolean.parseBoolean(c[4])));
            }

            for (String linea : leerLineas(archivoServicios)) {
                String[] c = separar(linea, 7);
                Servicio servicio = new Servicio(c[1], c[2], CategoriaServicio.valueOf(c[3]),
                        Double.parseDouble(c[4]), UnidadCobro.valueOf(c[5]), Boolean.parseBoolean(c[6]));
                buscarProveedor(proveedores, c[0]).agregarServicio(servicio);
            }

            for (String linea : leerLineas(archivoEventos)) {
                String[] c = separar(linea, 10);
                eventos.add(new Evento(c[0], c[1], c[2], c[3], TipoEvento.valueOf(c[4]),
                        LocalDateTime.parse(c[5]), Integer.parseInt(c[6]), c[7], Integer.parseInt(c[8]),
                        EstadoEvento.valueOf(c[9])));
            }

            for (String linea : leerLineas(archivoLineas)) {
                String[] c = separar(linea, 7);
                LineaEvento nueva = new LineaEvento(c[1], c[2], c[3], UnidadCobro.valueOf(c[4]),
                        Double.parseDouble(c[5]), Integer.parseInt(c[6]));
                buscarEvento(eventos, c[0]).getLineas().add(nueva);
            }
        } catch (RuntimeException ex) {
            throw new IOException("Los archivos de datos están dañados o incompletos.", ex);
        }

        gestor.setDatos(proveedores, eventos);
    }

    private static List<String> leerLineas(Path archivo) throws IOException {
        List<String> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return resultado;
        }
        for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
            if (!linea.isBlank()) {
                resultado.add(linea);
            }
        }
        return resultado;
    }

    private static String[] separar(String linea, int cantidad) {
        String[] campos = linea.split("\\|", -1);
        if (campos.length != cantidad) {
            throw new IllegalArgumentException("Línea con formato incorrecto: " + linea);
        }
        return campos;
    }

    private static String unir(String... campos) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                texto.append("|");
            }
            texto.append(limpiar(campos[i]));
        }
        return texto.toString();
    }

    private static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("|", "/").replace("\r", " ").replace("\n", " ");
    }

    private static Proveedor buscarProveedor(List<Proveedor> proveedores, String codigo) {
        for (Proveedor p : proveedores) {
            if (p.getCodigo().equals(codigo)) {
                return p;
            }
        }
        throw new IllegalArgumentException("No existe el proveedor " + codigo);
    }

    private static Evento buscarEvento(List<Evento> eventos, String codigo) {
        for (Evento e : eventos) {
            if (e.getCodigo().equals(codigo)) {
                return e;
            }
        }
        throw new IllegalArgumentException("No existe el evento " + codigo);
    }

}
package clases;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author luisa
 */
public class GestorSistema {

    private List<Proveedor> proveedores;
    private List<Evento> eventos;

    public GestorSistema() {
        this.proveedores = new ArrayList<>();
        this.eventos = new ArrayList<>();
    }
    
    //Accesores

    public List<Proveedor> getProveedores() {
        return proveedores;
    }

    public List<Evento> getEventos() {
        return eventos;
    }

    public void setDatos(List<Proveedor> proveedores, List<Evento> eventos) {
        this.proveedores = (proveedores != null) ? proveedores : new ArrayList<>();
        this.eventos = (eventos != null) ? eventos : new ArrayList<>();
    }

    //Proveedores y Catalogo

    public void agregarProveedor(Proveedor nuevo) throws IllegalArgumentException {
        if (nuevo == null || nuevo.getCodigo() == null || nuevo.getCodigo().isBlank()) {
            throw new IllegalArgumentException("El proveedor debe tener un código válido.");
        }
        for (Proveedor p: proveedores) {
            if (p.getCodigo().equalsIgnoreCase(nuevo.getCodigo().trim())) {
                throw new IllegalArgumentException("Ya existe un proveedor con el código: " + nuevo.getCodigo());
            }
        }
        proveedores.add(nuevo);
    }

    public List<Proveedor> obtenerProveedoresActivos() {
        List<Proveedor> activos = new ArrayList<>();
        for (Proveedor p: proveedores) {
            if (p.isActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    //Eventos y Reglas del Negocio

    public void registrarEvento(Evento nuevo) throws IllegalArgumentException {
        validarEvento(nuevo, true);
        eventos.add(nuevo);
    }

    public void validarEvento(Evento evento, boolean esEventoNuevo) throws IllegalArgumentException {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es nulo.");
        }
        if (evento.getCodigo() == null || evento.getCodigo().isBlank()) {
            throw new IllegalArgumentException("El evento debe tener un código.");
        }
        if (esEventoNuevo) {
            for (Evento e: eventos) {
                if (e.getCodigo().equalsIgnoreCase(evento.getCodigo().trim())) {
                    throw new IllegalArgumentException("Ya existe un evento con el código: " + evento.getCodigo());
                }
            }
            if (evento.getFechaHoraInicio() != null && evento.getFechaHoraInicio().toLocalDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("No se pueden agendar eventos en una fecha pasada.");
            }
        }
        if (evento.getCantidadInvitados() <= 0) {
            throw new IllegalArgumentException("La cantidad de invitados debe ser mayor que cero.");
        }
        if (evento.getHorasDuracion() < 1) {
            throw new IllegalArgumentException("La duración del evento debe ser de al menos 1 hora.");
        }
    }

    public boolean existeServicioEnEvento(Evento evento, String codigoServicio) {
        if (evento == null || codigoServicio == null) {
            return false;
        }
        for (LineaEvento linea : evento.getLineas()) {
            if (codigoServicio.equalsIgnoreCase(linea.getCodigoServicio())) {
                return true;
            }
        }
        return false;
    }

    public void agregarLineaAEvento(Evento evento, LineaEvento nuevaLinea) throws IllegalArgumentException {
        if (evento == null || nuevaLinea == null) {
            throw new IllegalArgumentException("Datos de línea o evento inválidos.");
        }
        if (existeServicioEnEvento(evento, nuevaLinea.getCodigoServicio())) {
            throw new IllegalArgumentException("Este servicio ya está agregado al evento. Modifique su cantidad.");
        }
        evento.getLineas().add(nuevaLinea);
    }

    //Busquedas y Consultas

    public List<Evento> obtenerEventosPorMesAnio(int mes, int anio) {
        List<Evento> resultado = new ArrayList<>();
        for (Evento e: eventos) {
            if (e.getFechaHoraInicio() != null &&
                e.getFechaHoraInicio().getMonthValue() == mes &&
                e.getFechaHoraInicio().getYear() == anio) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Evento> buscarEventosPorNombre(String texto) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        List<Evento> resultado = new ArrayList<>();
        for (Evento e: eventos) {
            if (e.getNombre() != null && e.getNombre().toLowerCase().contains(filtro)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Evento> buscarEventosPorCliente(String texto) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        List<Evento> resultado = new ArrayList<>();
        for (Evento e: eventos) {
            if (e.getNombreCliente() != null && e.getNombreCliente().toLowerCase().contains(filtro)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Evento> buscarEventosPorFecha(LocalDate fecha) {
        List<Evento> resultado = new ArrayList<>();
        if (fecha == null) {
            return resultado;
        }
        for (Evento e: eventos) {
            if (e.getFechaHoraInicio() != null && e.getFechaHoraInicio().toLocalDate().equals(fecha)) {
                resultado.add(e);
            }
        }
        return resultado;
    }
}

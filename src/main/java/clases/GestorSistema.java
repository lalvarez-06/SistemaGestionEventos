package clases;

import clases.CategoriaServicio;
import clases.EstadoEvento;
import clases.Evento;
import clases.LineaEvento;
import clases.Proveedor;
import clases.Servicio;
import clases.TipoEvento;
import clases.UnidadCobro;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
    
    public void datosPrecargados(){
        if(!proveedores.isEmpty() || !eventos.isEmpty()){
            return;
        }
        
        Proveedor p1 = new Proveedor("PRV-001", "Banquetes Delicias S.A.", "9988-7766", "contacto@delicias.hn", true);
        Proveedor p2 = new Proveedor("PRV-002", "Sonido e Iluminación Pro", "8877-6655", "info@sonidopro.hn", true);
        Proveedor p3 = new Proveedor("PRV-003", "Decoraciones Elegancia", "3344-5566", "ventas@elegancia.hn", true);
        Proveedor p4 = new Proveedor("PRV-004", "Salón Imperial Eventos", "2233-4455", "reservas@imperial.hn", true);
        
        Servicio s1 = new Servicio("SRV-001", "Buffet Ejecutivo 3 Tiempos", CategoriaServicio.ALIMENTACION, 350.00, UnidadCobro.POR_INVITADO, true);
        Servicio s2 = new Servicio("SRV-002", "Alquiler Equipo Audio DJ", CategoriaServicio.SONIDO_LUCES, 1200.00, UnidadCobro.POR_EVENTO, true);
        Servicio s3 = new Servicio("SRV-003", "Montaje Floral y Centros de Mesa", CategoriaServicio.DECORACION, 4500.00, UnidadCobro.POR_EVENTO, true);
        Servicio s4 = new Servicio("SRV-004", "Alquiler Salón Principal", CategoriaServicio.LOCAL, 2500.00, UnidadCobro.POR_HORA, true);
        
        p1.agregarServicio(s1);
        p2.agregarServicio(s2);
        p3.agregarServicio(s3);
        p4.agregarServicio(s4);
        
        proveedores.add(p1);
        proveedores.add(p2);
        proveedores.add(p3);
        proveedores.add(p4);
        
        // Evento 1: Confirmado en el mes actual
        Evento ev1 = new Evento("EVT-001", "Cena Navideña Corporativa", "Inversiones Atlántida", "inversiones@atlantida.com", TipoEvento.CORPORATIVO,
            LocalDateTime.of(2026, 12, 18, 20, 0), 5, "Palacio Real", 80, EstadoEvento.CONFIRMADO);
        
        ev1.agregarLinea(new LineaEvento(s1.getCodigo(), p1.getNombre(), s1.getDescripcion(), s1.getUnidadCobro(), s1.getCostoUnitario(), 80));
        ev1.agregarLinea(new LineaEvento(s2.getCodigo(), p2.getNombre(), s2.getDescripcion(), s2.getUnidadCobro(), s2.getCostoUnitario(), 5));

        // Evento 2: Cotizado para el próximo mes
        Evento ev2 = new Evento("EVT-002", "Boda Familia Martínez-López", "Carlos Martínez", "9751-6542", TipoEvento.BODA,
            LocalDateTime.of(2027, 1, 24, 17, 30), 6, "Hotel Clarion", 120, EstadoEvento.COTIZADO);
        
        ev2.agregarLinea(new LineaEvento(s1.getCodigo(), p1.getNombre(), s1.getDescripcion(), s1.getUnidadCobro(), s1.getCostoUnitario(), 120));
        ev2.agregarLinea(new LineaEvento(s3.getCodigo(), p3.getNombre(), s3.getDescripcion(), s3.getUnidadCobro(), s3.getCostoUnitario(), 1));
        ev2.agregarLinea(new LineaEvento(s4.getCodigo(), p4.getNombre(), s4.getDescripcion(), s4.getUnidadCobro(), s4.getCostoUnitario(), 6));

        // Evento 3: Cancelado
        Evento ev3 = new Evento("EVT-003", "Conferencia Anual Tech", "Asociación de Ingenieros", "contacto@ascningenieros.com", TipoEvento.CORPORATIVO,
            LocalDateTime.of(2026, 12, 22, 11, 15), 4, "Salon de Conferencias Artemisa", 50, EstadoEvento.CANCELADO);
        
        ev3.agregarLinea(new LineaEvento(s4.getCodigo(), p4.getNombre(), s4.getDescripcion(), s4.getUnidadCobro(), s4.getCostoUnitario(), 4));

        eventos.add(ev1);
        eventos.add(ev2);
        eventos.add(ev3);
    }
    
    
    
    
    
    
    
    public static class ResumenTipoEvento {
    private final TipoEvento tipoEvento;
    private final int cantidadEventos;
    private final double montoTotal;
    private final double costoPromedio;

    public ResumenTipoEvento(TipoEvento tipoEvento, int cantidadEventos, double montoTotal, double costoPromedio) {
        this.tipoEvento = tipoEvento;
        this.cantidadEventos = cantidadEventos;
        this.montoTotal = montoTotal;
        this.costoPromedio = costoPromedio;
    }

    public TipoEvento getTipoEvento(){
        return tipoEvento;
    }
    public int getCantidadEventos(){
        return cantidadEventos;
    }
    public double getMontoTotal(){
        return montoTotal;
    }
    public double getCostoPromedio(){
        return costoPromedio;
    }
    
    }

    public List<Evento> obtenerEventosPorRango(LocalDate inicio, LocalDate fin) {
        List<Evento> filtrados = new ArrayList<>();
        for (Evento ev : eventos) {
            if (ev != null && ev.getFechaHoraInicio() != null) {
                LocalDate fecha = ev.getFechaHoraInicio().toLocalDate();
                if (!fecha.isBefore(inicio) && !fecha.isAfter(fin)) {
                    filtrados.add(ev);
                }
            }
        }
        return filtrados;
    }

    public double calcularMontoTotalEventos(List<Evento> listaEventos) {
        double total = 0.0;
        for (Evento ev : listaEventos) {
            if (ev != null) {
                if(ev.getEstado() == EstadoEvento.CANCELADO){
                    continue;
                }
                total += ev.calcularTotal();
            }
        }
        return total;
    }

    public List<ResumenTipoEvento> generarReportePorTipo(LocalDate inicio, LocalDate fin) {
        List<Evento> base = obtenerEventosPorRango(inicio, fin);

        Map<TipoEvento, List<Evento>> agrupados = new EnumMap<>(TipoEvento.class);
        for (Evento ev : base) {
            if (ev != null && ev.getTipoEvento() != null) {
                agrupados.computeIfAbsent(ev.getTipoEvento(), k -> new ArrayList<>()).add(ev);
            }
        }

        List<ResumenTipoEvento> resultado = new ArrayList<>();
        for (Map.Entry<TipoEvento, List<Evento>> entry : agrupados.entrySet()) {
            int cantidad = entry.getValue().size();
            double monto = calcularMontoTotalEventos(entry.getValue());
            double promedio = cantidad > 0 ? monto / cantidad : 0.0;
            resultado.add(new ResumenTipoEvento(entry.getKey(), cantidad, monto, promedio));
        }
        return resultado;
    }
        
}

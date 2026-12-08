package clases;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author luisa
 */
public class Evento {
    
    private static final double TASA_ISV = 0.15;
    
    private String codigo, nombre, nombreCliente, contactoCliente;
    private TipoEvento tipoEvento;
    private LocalDateTime fechaHoraInicio;
    private int horasDuracion;
    private String lugar;
    private int cantidadInvitados;
    private EstadoEvento estado;
    private List<LineaEvento> lineas;

    public Evento(String codigo, String nombre, String nombreCliente, String contactoCliente, TipoEvento tipoEvento,
                  LocalDateTime fechaHoraInicio, int horasDuracion, String lugar, int cantidadInvitados, EstadoEvento estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.nombreCliente = nombreCliente;
        this.contactoCliente = contactoCliente;
        this.tipoEvento = tipoEvento;
        this.fechaHoraInicio = fechaHoraInicio;
        this.horasDuracion = horasDuracion;
        this.lugar = lugar;
        this.cantidadInvitados = cantidadInvitados;
        this.estado = estado;
        lineas = new ArrayList<LineaEvento>();
    }
    
    //Accesores y Mutadores

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getContactoCliente() {
        return contactoCliente;
    }

    public void setContactoCliente(String contactoCliente) {
        this.contactoCliente = contactoCliente;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(TipoEvento tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
    }

    public int getHorasDuracion() {
        return horasDuracion;
    }

    public void setHorasDuracion(int horasDuracion) {
        this.horasDuracion = horasDuracion;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public int getCantidadInvitados() {
        return cantidadInvitados;
    }

    public void setCantidadInvitados(int cantidadInvitados) {
        this.cantidadInvitados = cantidadInvitados;
    }

    public EstadoEvento getEstado() {
        return estado;
    }

    public void setEstado(EstadoEvento estado) {
        this.estado = estado;
    }

    public List<LineaEvento> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaEvento> lineas) {
        this.lineas = lineas;
    }
    
    //Metodos
    
    public double calcularSubtotal() {
        double subtotal = 0.0;
        for (LineaEvento linea : lineas) {
            subtotal += linea.calcularSubtotal(cantidadInvitados, horasDuracion);
        }
        return subtotal;
    }
    
    public double calcularISV(){
        return Math.round(calcularSubtotal() * TASA_ISV * 100.0) / 100.0;
    }
    
    public double calcularTotal(){
        return calcularSubtotal() + calcularISV();
    }
    
    public boolean tieneServicios(){
        return lineas != null && !lineas.isEmpty();
    }
    
    public void agregarLinea(LineaEvento linea){
        if(linea == null) return;
        for(LineaEvento l: lineas){
            if(l.getCodigoServicio() != null && l.getCodigoServicio().equals(linea.getCodigoServicio())){
                System.out.println("La linea ya existe.");
                return;
            }
        }
        lineas.add(linea);
        System.out.println("Linea agregada al evento.");
    }
    
}

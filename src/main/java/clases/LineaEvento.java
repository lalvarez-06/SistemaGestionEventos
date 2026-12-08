package clases;

/**
 *
 * @author luisa
 */
public class LineaEvento {
    
    private String codigoServicio, nombreProveedor, descripcion;
    private UnidadCobro unidadCobro;
    private double costoUnitario;
    private int cantidad;

    public LineaEvento(String codigoServicio, String nombreProveedor, String descripcion, UnidadCobro unidadCobro, double costoUnitario, int cantidad) {
        this.codigoServicio = codigoServicio;
        this.nombreProveedor = nombreProveedor;
        this.descripcion = descripcion;
        this.unidadCobro = unidadCobro;
        this.costoUnitario = costoUnitario;
        this.cantidad = cantidad;
    }
    
    //Accesores y Mutadores

    public String getCodigoServicio() {
        return codigoServicio;
    }

    public void setCodigoServicio(String codigoServicio) {
        this.codigoServicio = codigoServicio;
    }

    public String getNombreProveedor() {
        return nombreProveedor;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedor = nombreProveedor;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public UnidadCobro getUnidadCobro() {
        return unidadCobro;
    }

    public void setUnidadCobro(UnidadCobro unidadCobro) {
        this.unidadCobro = unidadCobro;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    
    //Metodos
    
    public int cantidadFacturada(int cantidadInvitados, int horasDuracion) {
        return unidadCobro.cantidadFacturada(cantidadInvitados, horasDuracion, cantidad);
    }

    public double calcularSubtotal(int cantidadInvitados, int horasDuracion) {
        return unidadCobro.calcularMonto(costoUnitario, cantidadInvitados, horasDuracion, cantidad);
    }

    @Override
    public String toString() {
        return codigoServicio + " | " + nombreProveedor + " (" + unidadCobro + ")";
    }
    
}

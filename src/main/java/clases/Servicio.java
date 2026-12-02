package clases;

/**
 *
 * @author luisa
 */
public class Servicio {
    
    private String codigo, descripcion;
    private CategoriaServicio categoria;
    private double costoUnitario;
    private UnidadCobro unidadCobro;
    private boolean activo;

    public Servicio(String codigo, String descripcion, CategoriaServicio categoria, double costoUnitario, UnidadCobro unidadCobro, boolean activo) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.costoUnitario = costoUnitario;
        this.unidadCobro = unidadCobro;
        this.activo = activo;
    }
    
    //Accesores y Mutadores

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public CategoriaServicio getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaServicio categoria) {
        this.categoria = categoria;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public UnidadCobro getUnidadCobro() {
        return unidadCobro;
    }

    public void setUnidadCobro(UnidadCobro unidadCobro) {
        this.unidadCobro = unidadCobro;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    //Metodos
    
    @Override
    public String toString(){
        return descripcion + " (" + unidadCobro + " | L. " + String.format("%.2f", costoUnitario) + ")";
    }
    
}

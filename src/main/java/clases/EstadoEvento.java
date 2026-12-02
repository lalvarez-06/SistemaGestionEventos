package clases;

/**
 *
 * @author luisa
 */
public enum EstadoEvento {
    
    COTIZADO("Activo"),
    CONFIRMADO("Inactivo"),
    REALIZADO("Realizado"),
    CANCELADO("Cancelado");
    
    private final String etiqueta;

    EstadoEvento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
    
}

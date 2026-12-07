package clases;

/**
 *
 * @author luisa
 */
public enum EstadoEvento {
    
    COTIZADO("Inactivo"),
    CONFIRMADO("Activo"),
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

package clases;

/**
 *
 * @author luisa
 */
public enum CategoriaServicio {
    LOCAL("Local"),
    ALIMENTACION("Alimentacion"),
    MOBILIARIO("Mobiliario"),
    DECORACION("Decoracion"),
    SONIDO_LUCES("Sonido y Luces"),
    FOTOGRAFIA("Fotografia"),
    TRANSPORTE("Transporte"),
    SEGURIDAD("Seguridad"),
    OTRO("Otro");
    
    private final String etiqueta;

    CategoriaServicio(String etiqueta) {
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

package clases;

/**
 *
 * @author luisa
 */

public enum TipoEvento {
    BODA("Boda"),
    CUMPLEANOS("Cumpleaños"),
    QUINCEANOS("15 años"),
    CORPORATIVO("Evento Corporativo"),
    GRADUACION("Graduación"),
    OTRO("Otro");

    private final String etiqueta;

    TipoEvento(String etiqueta) {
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

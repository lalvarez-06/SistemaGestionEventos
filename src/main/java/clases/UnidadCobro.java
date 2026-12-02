package clases;

/**
 *
 * @author luisa
 */

public enum UnidadCobro {
    POR_INVITADO("Por Invitado"),
    POR_EVENTO("Por Evento"),
    POR_HORA("Por Hora");

    private final String etiqueta;

    UnidadCobro(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double calcularMonto(double costoUnitario, int cantidadInvitados, int horasDuracion) {
        switch(this){
            case POR_INVITADO:
                return costoUnitario * cantidadInvitados;
            case POR_EVENTO:
                return costoUnitario;
            case POR_HORA:
                return costoUnitario * horasDuracion;
            default:
                return 0.0;
        }
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

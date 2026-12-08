package clases;

/**
 *
 * @author luisa
 */

public enum UnidadCobro {

    POR_INVITADO("Por Invitado") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return invitados;
        }
    },
    POR_EVENTO("Por Evento") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return cantidadLinea;
        }

        @Override
        public boolean usaCantidad() {
            return true;
        }
    },
    POR_HORA("Por Hora") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return horas;
        }
    };

    private final String etiqueta;

    UnidadCobro(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Unidades que se multiplican por el costo unitario según la forma de cobro. */
    public abstract int cantidadFacturada(int invitados, int horas, int cantidadLinea);

    /** Solo POR_EVENTO permite que el usuario escriba una cantidad. */
    public boolean usaCantidad() {
        return false;
    }

    public double calcularMonto(double costoUnitario, int invitados, int horas, int cantidadLinea) {
        return costoUnitario * cantidadFacturada(invitados, horas, cantidadLinea);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

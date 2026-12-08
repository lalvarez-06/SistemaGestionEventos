package clases;

/**
 *
 * @author luisa
 */

package clases;

public enum UnidadCobro {

    POR_INVITADO("Por Invitado","el costo unitario se multiplica por la cantidad de invitados del evento.") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return invitados;
        }
    },
    POR_EVENTO("Por Evento",
            "monto fijo: se cobra el costo unitario tal cual (por la cantidad indicada).") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return cantidadLinea;
        }

        @Override
        public boolean usaCantidad() {
            return true;
        }
    },
    POR_HORA("Por Hora",
            "el costo unitario se multiplica por la duración del evento en horas.") {
        @Override
        public int cantidadFacturada(int invitados, int horas, int cantidadLinea) {
            return horas;
        }
    };

    private final String etiqueta;
    private final String explicacion;

    UnidadCobro(String etiqueta, String explicacion) {
        this.etiqueta = etiqueta;
        this.explicacion = explicacion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getExplicacion() {
        return explicacion;
    }

    public abstract int cantidadFacturada(int invitados, int horas, int cantidadLinea);

    public boolean usaCantidad() {
        return false;
    }

    public double calcularMonto(double costoUnitario, int invitados, int horas, int cantidadLinea) {
        return costoUnitario * cantidadFacturada(invitados, horas, cantidadLinea);
    }
    
    public double calcularMonto(double costoUnitario, int invitados, int horas) {
        return calcularMonto(costoUnitario, invitados, horas, 1);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

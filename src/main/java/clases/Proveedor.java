package clases;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author luisa
 */
public class Proveedor {
    
    private String codigo, nombre, telefono, correo;
    private boolean activo;
    private List<Servicio> servicios;

    public Proveedor(String nombre, String telefono, String correo, boolean estado) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.activo = estado;
        servicios = new ArrayList<Servicio>();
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<Servicio> getServicios() {
        return servicios;
    }

    public void setServicios(ArrayList<Servicio> servicios) {
        this.servicios = servicios;
    }

    //Metodos
    
    @Override
    public String toString(){
        return nombre + (activo ? " (Activo)" : " (Inactivo)" );
    }
    
}

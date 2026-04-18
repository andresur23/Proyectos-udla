package modelo;
import admin.Casa;
public class Transaccion {

    private TipoAccion accion;
    private String descripcion;
    private double monto;

    public Transaccion(TipoAccion accion, String descripcion, double monto) {
        this.accion = accion;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    public TipoAccion getAccion() {
        return accion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getMonto() {
        return monto;
    }
}
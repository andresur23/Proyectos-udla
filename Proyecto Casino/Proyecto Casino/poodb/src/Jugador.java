public class Jugador {

    private int id;
    private String nombre;
    private String password;
    private double saldo;

    public Jugador(int id, String nombre, String password, double saldo) {
        this.id = id;
        this.nombre = nombre;
        this.password = password;
        this.saldo = saldo;
    }

    // GETTERS
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPassword() {
        return password;
    }

    public double getSaldo() {
        return saldo;
    }

    // SETTERS
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
}

package admin;
import modelo.*;
import java.sql.*;
import java.util.Scanner;

public class Casa extends Admin {
    /** Constructor con  herencia**/
    public Casa(Connection conn, Scanner sc) {
        super(conn, sc);
    }
    /** menu con sobrecarga de la clase padre **/
    @Override
    public void menu() {

        int op;
        do {
            System.out.println("\n=== CASA ===");
            System.out.println("1. Ver transacciones");
            System.out.println("2. Total ganancias");
            System.out.println("3. Volver");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> listar();
                case 2 -> totalGanancias();
            }

        } while (op != 3);
    }
    /** Por cada accion del jugador la casa gana o pierde
     * y lo guarda en la base de datos **/
    public void registrarTransaccion(Transaccion t, Jugador j) {

        String sql = """
            INSERT INTO transacciones(accion, descripcion, monto, id_jugador)
            VALUES (?,?,?,?)
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getAccion().name());
            ps.setString(2, t.getDescripcion());
            ps.setDouble(3, t.getMonto());
            ps.setInt(4, j.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
     /** Saca de la base de datos todos los movimientos **/
    private void listar() {
        String sql = "SELECT * FROM transacciones";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getString("accion") + " | " +
                                rs.getString("descripcion") + " | $" +
                                rs.getDouble("monto")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
     /** Muestra el valor total de lo obtenido
      * Saca los valores de el servidor y los suma **/
    private void totalGanancias() {
        String sql = "SELECT SUM(monto) total FROM transacciones WHERE accion='GANANCIA'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Total ganado por la casa: $" + rs.getDouble("total"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}




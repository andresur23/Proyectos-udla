import javax.sql.rowset.serial.SQLOutputImpl;
import java.sql.*;
import java.util.Scanner;

public class Utilidades {

    Scanner sc = new Scanner(System.in);

    // ===== CONEXIÓN =====
    public Connection getConnection() {

        String url = "jdbc:mysql://localhost:3306/casino";
        String user = "root";
        String pass = "sasa"; // tu contraseña

        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== REGISTRAR JUGADOR =====
    public void registrarJugador(Connection conn) {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        System.out.print("Saldo inicial: ");
        double saldo = sc.nextDouble();
        sc.nextLine();

        String sql = "INSERT INTO jugador(nombre, password, saldo) VALUES (?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.setString(2, password);
            ps.setDouble(3, saldo);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                System.out.println("Jugador registrado con ID: " + rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== LOGIN =====
    public Jugador login(Connection conn) {

        System.out.print("ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Password: ");
        String pass = sc.nextLine();

        String sql = "SELECT * FROM jugador WHERE id=? AND password=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, pass);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Jugador(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("password"),
                        rs.getDouble("saldo")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== ACTUALIZAR SALDO =====
    public void actualizarSaldo(Connection conn, Jugador j) {

        String sql = "UPDATE jugador SET saldo=? WHERE id=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, j.getSaldo());
            ps.setInt(2, j.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== JUEGO 1: CARA O CRUZ =====
    /*
        Reglas:
        - El jugador apuesta un monto
        - El sistema lanza una moneda (cara o cruz)
        - Si acierta → gana el mismo monto
        - Si falla → pierde el monto apostado
    */
    public void caraCruz(Connection conn, Jugador j) {

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();

        if (apuesta > j.getSaldo()) {
            System.out.println("Saldo insuficiente.");
            return;
        }

        int moneda = (int) (Math.random() * 2); // 0 = cara, 1 = cruz
        int eleccion;

        System.out.print("Elige (0 = Cara, 1 = Cruz): ");
        eleccion = sc.nextInt();

        if (moneda == eleccion) {
            j.setSaldo(j.getSaldo() + apuesta);
            System.out.println("¡Ganaste!");
        } else {
            j.setSaldo(j.getSaldo() - apuesta);
            System.out.println("Perdiste.");
        }

        actualizarSaldo(conn, j);
    }


    // ===== JUEGO 2: TRAGAMONEDAS =====
    /*
        Reglas:
        - El jugador apuesta un monto
        - El sistema genera 3 números aleatorios (1–3)
        - Si los 3 números son iguales → gana x3
        - Si solo 2 coinciden → gana x1
        - Si ninguno coincide → pierde la apuesta
    */
    public void tragamonedas(Connection conn, Jugador j) {
        System.out.println(" Reglas:\n" +
                "        - El jugador apuesta un monto\n" +
                "        - El sistema genera 3 números aleatorios (1–3)\n" +
                "        - Si los 3 números son iguales → gana x3\n" +
                "        - Si solo 2 coinciden → gana x2\n" +
                "        - Si ninguno coincide → pierde la apuesta");

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();

        if (apuesta > j.getSaldo()) {
            System.out.println("Saldo insuficiente.");
            return;
        }

        int n1 = (int) (Math.random() * 3) + 1;
        int n2 = (int) (Math.random() * 3) + 1;
        int n3 = (int) (Math.random() * 3) + 1;

        System.out.println("Resultado: " + n1 + " | " + n2 + " | " + n3);

        if (n1 == n2 && n2 == n3) {
            j.setSaldo(j.getSaldo() + apuesta * 3);
            System.out.println("¡TRIPLE! Ganaste x3");
        } else if (n1 == n2 || n1 == n3 || n2 == n3) {
            j.setSaldo(j.getSaldo() + apuesta);
            System.out.println("¡Par! Ganaste x2");
        } else {
            j.setSaldo(j.getSaldo() - apuesta);
            System.out.println("Perdiste.");
        }

        actualizarSaldo(conn, j);
    }


    // ===== EDITAR JUGADOR =====
    public void editarJugador(Connection conn) {

        try {
            System.out.print("Ingrese ID: ");
            int id = sc.nextInt();
            sc.nextLine(); // LIMPIA BUFFER

            System.out.print("Ingrese password: ");
            String pass = sc.nextLine();

            String sqlVerificar = "SELECT * FROM jugador WHERE id=? AND password=?";
            String sqlActualizar = "UPDATE jugador SET nombre=?, saldo=? WHERE id=?";

            PreparedStatement psVer = conn.prepareStatement(sqlVerificar);
            psVer.setInt(1, id);
            psVer.setString(2, pass);

            ResultSet rs = psVer.executeQuery();

            if (rs.next()) {

                System.out.print("Nuevo nombre: ");
                String nuevoNombre = sc.nextLine();

                System.out.print("Nuevo saldo: ");
                double nuevoSaldo = sc.nextDouble();
                sc.nextLine(); // LIMPIA BUFFER

                PreparedStatement psUpd = conn.prepareStatement(sqlActualizar);
                psUpd.setString(1, nuevoNombre);
                psUpd.setDouble(2, nuevoSaldo);
                psUpd.setInt(3, id);
                psUpd.executeUpdate();

                System.out.println("Jugador actualizado correctamente.");

            } else {
                System.out.println("ID o password incorrectos.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
// ===== ELIMINAR JUGADOR =====

    public void eliminarJugador(Connection conn) {

        System.out.print("Ingrese ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Ingrese password: ");
        String pass = sc.nextLine();

        String sql = "DELETE FROM jugador WHERE id=? AND password=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, pass);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("Jugador eliminado correctamente.");
            } else {
                System.out.println("ID o password incorrectos.");
            }

        } catch (Exception e) {
            System.out.println("Ocurrió un error");
        }
    }




}


package admin;

import java.sql.*;
import java.util.Scanner;

public class Administrador extends Admin {

    private int id;
    private String cedula;
    private String nombre;

    /**
     * Constructor base del administrador
     * Se utiliza principalmente para iniciar sesión,
     * recibiendo la conexión a la base de datos y el scanner
     */
    public Administrador(Connection conn, Scanner sc) {
        super(conn, sc);
    }

    /**
     * Constructor completo del administrador
     * Se usa cuando el administrador ya fue validado
     * y sus datos vienen desde la base de datos
     */
    public Administrador(int id, String cedula, String nombre, Connection conn, Scanner sc) {
        super(conn, sc);
        this.id = id;
        this.cedula = cedula;
        this.nombre = nombre;
    }

    /**
     * Permite iniciar sesión como administrador
     * Solicita la cédula, consulta la base de datos
     * y devuelve un objeto Administrador si existe
     */
    public Administrador loginAdmin() {

        System.out.print("Cédula: ");
        String cedula = sc.nextLine();

        String sql = "SELECT * FROM administradores WHERE cedula = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cedula);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Administrador encontrado - Acceso concedido");

                return new Administrador(
                        rs.getInt("idadmin"),
                        rs.getString("cedula"),
                        rs.getString("nombread"),
                        conn,
                        sc
                );

            } else {
                System.out.println("No existe un administrador con esa cédula");
            }

        } catch (Exception e) {
            System.out.println("Error al intentar iniciar sesión como administrador");
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Muestra el menú principal del administrador
     * Desde este menú se gestionan administradores
     * jugadores y las opciones de la casa
     */
    @Override
    public void menu() {

        Casa casa = new Casa(conn, sc);
        int op;

        do {
            System.out.println("\n=== ADMIN ===");
            System.out.println("1. Registrar administrador");
            System.out.println("2. Listar administradores");
            System.out.println("3. Eliminar administrador");
            System.out.println("4. Eliminar jugador");
            System.out.println("5. Menú Casa");
            System.out.println("6. Volver");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> registrar();
                case 2 -> listar();
                case 3 -> eliminar();
                case 4 -> eliminarJugador();
                case 5 -> casa.menu();
            }

        } while (op != 6);
    }

    /**
     * Registra un nuevo administrador en la base de datos
     * Solicita los datos necesarios y los guarda
     */
    private void registrar() {

        System.out.print("Cédula: ");
        String cedula = sc.nextLine();
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        String sql = "INSERT INTO administradores(cedula, nombread) VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setString(2, nombre);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Muestra en pantalla todos los administradores
     * registrados en la base de datos
     */
    private void listar() {

        String sql = "SELECT * FROM administradores";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("idadmin") + " | " +
                                rs.getString("cedula") + " | " +
                                rs.getString("nombread")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Elimina un administrador de la base de datos
     * usando el ID ingresado
     */
    private void eliminar() {

        System.out.print("ID administrador: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM administradores WHERE idadmin=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Elimina un jugador del sistema mediante su ID
     * Esta acción está reservada para administradores
     */
    private void eliminarJugador() {

        System.out.print("ID jugador: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM jugador WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



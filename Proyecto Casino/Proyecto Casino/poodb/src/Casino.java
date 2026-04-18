import java.sql.Connection;
import java.util.Scanner;

public class Casino {

    static Utilidades util = new Utilidades();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        Connection conn = util.getConnection();
        int op;

        do {
            System.out.println("\n== CASINO ==");
            System.out.println("1. Registrar jugador");
            System.out.println("2. Menú de juegos");
            System.out.println("3. Editar jugador");
            System.out.println("4. Eliminar jugador");
            System.out.println("5. Salir");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> util.registrarJugador(conn);
                case 2 -> menuJuegos(conn);
                case 3 -> util.editarJugador(conn);
                case 4 -> util.eliminarJugador(conn);
                case 5 -> System.out.println("Hasta luego");
                default -> System.out.println("Opción inválida");
            }

        } while (op != 5);
    }

    static void menuJuegos(Connection conn) {

        Jugador j = util.login(conn);

        if (j == null) {
            System.out.println("Credenciales incorrectas.");
            return;
        }

        int op;
        do {
            System.out.println("\nJugador: " + j.getNombre());
            System.out.println("Saldo: $" + j.getSaldo());
            System.out.println("1. Cara o Cruz");
            System.out.println("2. Tragamonedas");
            System.out.println("3. Volver");
            System.out.print("Opción: ");
            op = sc.nextInt();

            switch (op) {
                case 1 -> util.caraCruz(conn, j);
                case 2 -> util.tragamonedas(conn, j);
            }

        } while (op != 3);
    }
}

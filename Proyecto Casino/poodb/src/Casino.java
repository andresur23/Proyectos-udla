import admin.Administrador;
import admin.Casa;
import modelo.Jugador;
import util.Utilidades;

import java.util.Scanner;

public class Casino {

    public static void main(String[] args) {
        /** Se crean objetos propios de Java y Desorrallador **/
        Utilidades util = new Utilidades();
        Scanner sc = new Scanner(System.in);
        Casa casa = new Casa(util.conn, sc);
        Administrador adminBase = new Administrador(util.conn, sc);
         /** Creacion de Menus **/
        int op;

        do {
            System.out.println("\n=== CASINO ===");
            System.out.println("1. Registrar jugador");
            System.out.println("2. Login jugador");
            System.out.println("3. Login administrador");
            System.out.println("4. Salir");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {

                case 1 -> util.registrarJugador(casa);

                case 2 -> {
                    Jugador j = util.loginJugador();
                    if (j != null) {
                        menuJugador(util, j, casa, sc);
                    } else
                    {
                        System.out.println("Jugador no Encontrado");
                    }
                }

                case 3 -> {
                    Administrador a = adminBase.loginAdmin();
                    if (a != null) {
                        a.menu();
                    }

                }
            }

        } while (op != 4);
    }
    /** funcion necesaria para desplegar el menu de Jugador pues este se envia al metodo menuJugador **/
    private static void menuJugador(Utilidades util, Jugador j, Casa casa, Scanner sc) {
       /**menu de Jugador**/
        int op;

        do {
            System.out.println("\n=== JUGADOR ===");
            System.out.println("Saldo: $" + j.getSaldo());
            System.out.println("1. Cara o Cruz");
            System.out.println("2. Tragamonedas");
            System.out.println("3. Blackjack Digital");
            System.out.println("4. Numero Magico");
            System.out.println("5. Editar saldo");
            System.out.println("6. Salir");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> util.caraCruz(j, casa);
                case 2 -> util.tragamonedas(j, casa);
                case 3 -> util.blackjack(j, casa);
                case 4 -> util.numeroMagico(j, casa);
                case 5 -> util.editarSaldo(j, casa);
            }

        } while (op != 6);
    }
}

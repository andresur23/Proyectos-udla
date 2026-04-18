package util;

import admin.Casa;
import modelo.Jugador;
import modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Function;

public class Utilidades {
    /** coneccion con sql **/
    public Connection conn;
    public Scanner sc = new Scanner(System.in);
    /** asigna la coneccion con la base de datos a conn **/
    public Utilidades() {
        conn = getConnection();
    }
    /**metodo que ingresa la direccion y credenciales de la base datos**/
    private Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/casino",
                    "root",
                    "sasa"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** REGISTRAR JUGADOR **/
    public void registrarJugador(Casa casa) {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();
        System.out.print("Saldo inicial: ");
        double saldo = sc.nextDouble();
        sc.nextLine();

        String sql = "INSERT INTO jugador(nombre,password,saldo) VALUES (?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.setString(2, password);
            ps.setDouble(3, saldo);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                Jugador j = new Jugador(rs.getInt(1), nombre, password, saldo);

                if (saldo > 0) {
                    casa.registrarTransaccion(
                            new Transaccion(TipoAccion.GANANCIA, "Registro de jugador", saldo),
                            j
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** LOGIN JUGADOR **/
    public Jugador loginJugador() {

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

    /** EDITAR SALDO **/
    public void editarSaldo(Jugador j, Casa casa) {

        System.out.print("Nuevo saldo: ");
        double nuevo = sc.nextDouble();
        sc.nextLine();

        double diff = nuevo - j.getSaldo();
        j.setSaldo(nuevo);
        actualizarSaldo(j);

        if (diff > 0) {
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.GANANCIA, "Recarga de saldo", diff),
                    j
            );
        }
    }

    /** CARA O CRUZ */
    public void caraCruz(Jugador j, Casa casa) {

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();
        sc.nextLine();

        if (apuesta > j.getSaldo() || apuesta <= 0) {
            System.out.println("Apuesta inválida.");
            return;
        }

        System.out.print("Elige (0 = Cara, 1 = Cruz): ");
        int eleccion = sc.nextInt();
        sc.nextLine();

        if (eleccion != 0 && eleccion != 1) {
            System.out.println("Elección inválida.");
            return;
        }

        int moneda = (int) (Math.random() * 2);

        System.out.println(moneda == 0 ? "Resultado: Cara" : "Resultado: Cruz");

        if (eleccion == moneda) {
            j.setSaldo(j.getSaldo() + apuesta);
            System.out.println("¡Ganaste!");
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Pérdida en Cara o Cruz", apuesta),
                    j
            );
        } else {
            j.setSaldo(j.getSaldo() - apuesta);
            System.out.println("Perdiste.");
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.GANANCIA, "Ganancia en Cara o Cruz", apuesta),
                    j
            );
        }

        actualizarSaldo(j);
    }

    /** TRAGAMONEDAS **/
    public void tragamonedas(Jugador j, Casa casa) {

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();
        sc.nextLine();

        if (apuesta > j.getSaldo()) return;

        int n1 = (int)(Math.random()*3)+1;
        int n2 = (int)(Math.random()*3)+1;
        int n3 = (int)(Math.random()*3)+1;

        System.out.println(n1 + " | " + n2 + " | " + n3);

        if (n1 == n2 && n2 == n3) {
            j.setSaldo(j.getSaldo() + apuesta * 3);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Pérdida en Tragamonedas", apuesta * 3),
                    j
            );
        } else if (n1 == n2 || n1 == n3 || n2 == n3) {
            j.setSaldo(j.getSaldo() + apuesta);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Pérdida en Tragamonedas", apuesta),
                    j
            );
        } else {
            j.setSaldo(j.getSaldo() - apuesta);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.GANANCIA, "Ganancia en Tragamonedas", apuesta),
                    j
            );
        }

        actualizarSaldo(j);
    }
    /**  NUMERO MAGICO **/
    public void numeroMagico(Jugador j, Casa casa) {

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();
        sc.nextLine();

        if (apuesta > j.getSaldo() || apuesta <= 0) {
            System.out.println("Apuesta inválida.");
            return;
        }

        System.out.print("Elige un número entre 1 y 5: ");
        int eleccion = sc.nextInt();
        sc.nextLine();

        if (eleccion < 1 || eleccion > 5) {
            System.out.println("Número inválido.");
            return;
        }

        int numero = (int)(Math.random() * 5) + 1;
        System.out.println("Número mágico: " + numero);

        if (eleccion == numero) {
            j.setSaldo(j.getSaldo() + apuesta * 5);
            System.out.println("¡Increíble! Ganaste 5 veces tu apuesta.");
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Pérdida en Número Mágico", apuesta * 5),
                    j
            );
        } else if (Math.abs(eleccion - numero) == 1) {
            j.setSaldo(j.getSaldo() + apuesta / 2);
            System.out.println("¡Casi! Recuperaste la mitad de tu apuesta.");
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Pérdida parcial en Número Mágico", apuesta / 2),
                    j
            );
        } else {
            j.setSaldo(j.getSaldo() - apuesta);
            System.out.println("Perdiste tu apuesta.");
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.GANANCIA, "Ganancia en Número Mágico", apuesta),
                    j
            );
        }

        actualizarSaldo(j);
    }
    /** JUEGO BLACKJACK PRO **/
    public void blackjack(Jugador j, Casa casa) {

        System.out.print("Monto a apostar: ");
        double apuesta = sc.nextDouble();
        sc.nextLine();

        if (apuesta > j.getSaldo() || apuesta <= 0) {
            System.out.println("Apuesta inválida.");
            return;
        }

        String[] palos = {"♠️", "♥️", "♦️", "♣️"};
        String[] valores = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        Random rand = new Random();

        /** función para generar carta **/
        Function<Void, String> generarCarta = (v) -> {
            return valores[rand.nextInt(valores.length)] + palos[rand.nextInt(palos.length)];
        };

        /** mano inicial jugador **/
        List<String> cartasJugador = new ArrayList<>();
        cartasJugador.add(generarCarta.apply(null));
        cartasJugador.add(generarCarta.apply(null));

        /** Mano inicial casa **/
        List<String> cartasCasa = new ArrayList<>();
        cartasCasa.add(generarCarta.apply(null));
        cartasCasa.add(generarCarta.apply(null));

        /** Calcular valor de mano **/
        int jugadorTotal = calcularValor(cartasJugador);
        int casaTotal = calcularValor(cartasCasa);

        System.out.println("Tus cartas: " + cartasJugador + " | Total: " + jugadorTotal);
        System.out.println("Carta visible de la casa: " + cartasCasa.get(0) + " | (otra oculta)");

        /** Reglas especiales iniciales **/
        aplicarPremiosEspeciales(cartasJugador, j, casa, apuesta);

        boolean turnoJugador = true;
        while (turnoJugador) {
            System.out.println("¿Quieres otra carta? (s/n): ");
            String resp = sc.nextLine();

            if (resp.equalsIgnoreCase("s")) {
                String nuevaCarta = generarCarta.apply(null);
                cartasJugador.add(nuevaCarta);
                jugadorTotal = calcularValor(cartasJugador);
                System.out.println("Nueva carta: " + nuevaCarta + " | Tus cartas: " + cartasJugador + " | Total: " + jugadorTotal);

                aplicarPremiosEspeciales(cartasJugador, j, casa, apuesta);

                if (jugadorTotal > 21) {
                    System.out.println("¡Te pasaste de 21! Pierdes.");
                    j.setSaldo(j.getSaldo() - apuesta);
                    casa.registrarTransaccion(
                            new Transaccion(TipoAccion.GANANCIA, "Jugador se pasó en Blackjack Pro", apuesta),
                            j
                    );
                    actualizarSaldo(j);
                    return;
                }
            } else {
                turnoJugador = false;
            }
        }

        /** Turno de la casa (estrategia simple: pedir hasta 17)  **/
        while (casaTotal < 17) {
            String nuevaCarta = generarCarta.apply(null);
            cartasCasa.add(nuevaCarta);
            casaTotal = calcularValor(cartasCasa);
        }

        System.out.println("Cartas de la casa: " + cartasCasa + " | Total: " + casaTotal);

        /** Comparación final */
        if (casaTotal > 21 || jugadorTotal > casaTotal) {
            System.out.println("¡Ganaste! Tu apuesta se duplica.");
            j.setSaldo(j.getSaldo() + apuesta);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Jugador ganó en Blackjack Pro", apuesta),
                    j
            );
        } else if (jugadorTotal == casaTotal) {
            System.out.println("Empate. No ganas ni pierdes.");
        } else {
            System.out.println("La casa gana. Pierdes tu apuesta.");
            j.setSaldo(j.getSaldo() - apuesta);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.GANANCIA, "Casa ganó en Blackjack Pro", apuesta),
                    j
            );
        }

        actualizarSaldo(j);
    }

    /** Función para calcular valor de cartas **/
    private int calcularValor(List<String> cartas) {
        int total = 0;
        int ases = 0;
        for (String c : cartas) {
            String valor = c.replaceAll("[^A-Z0-9]", "");
            if (valor.equals("A")) {
                ases++;
                total += 11;
            } else if (valor.equals("J") || valor.equals("Q") || valor.equals("K")) {
                total += 10;
            } else {
                total += Integer.parseInt(valor);
            }
        }
        while (total > 21 && ases > 0) {
            total -= 10; // convertir As de 11 a 1
            ases--;
        }
        return total;
    }

    // Función para aplicar premios especiales
    private void aplicarPremiosEspeciales(List<String> cartas, Jugador j, Casa casa, double apuesta) {
        // Dos Ases
        long ases = cartas.stream().filter(c -> c.startsWith("A")).count();
        if (ases >= 2) {
            System.out.println("¡Moñona! Dos Ases. Premio triple.");
            j.setSaldo(j.getSaldo() + apuesta * 3);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Moñona de Ases", apuesta * 3),
                    j
            );
        }

        // Tres 7
        long sietes = cartas.stream().filter(c -> c.startsWith("7")).count();
        if (sietes >= 3) {
            System.out.println("¡Jackpot del 7! Premio por 7.");
            j.setSaldo(j.getSaldo() + apuesta * 7);
            casa.registrarTransaccion(
                    new Transaccion(TipoAccion.PERDIDA, "Jackpot de 7", apuesta * 7),
                    j
            );
        }

        /** A + J/Q/K del mismo palo **/
        for (String c1 : cartas) {
            if (c1.startsWith("A")) {
                for (String c2 : cartas) {
                    if ((c2.startsWith("J") || c2.startsWith("Q") || c2.startsWith("K")) && c1.charAt(c1.length()-2) == c2.charAt(c2.length()-2)) {
                        System.out.println("¡Combo especial A + figura del mismo palo! Premio doble.");
                        j.setSaldo(j.getSaldo() + apuesta * 2);
                        casa.registrarTransaccion(
                                new Transaccion(TipoAccion.PERDIDA, "Combo A + Figura", apuesta * 2),
                                j
                        );
                    }
                }
            }
        }
    }

    private void actualizarSaldo(Jugador j) {

        String sql = "UPDATE jugador SET saldo=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, j.getSaldo());
            ps.setInt(2, j.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

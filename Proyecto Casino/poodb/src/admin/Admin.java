package admin;

import java.sql.Connection;
import java.util.Scanner;

public abstract class Admin {
    /** Atributos usados para funciones
     * que utilizan base de datos, se usa protected para que herede
     */
    protected Connection conn;
    protected Scanner sc;
    /** cinstructor **/
    public Admin(Connection conn, Scanner sc) {
        this.conn = conn;
        this.sc = sc;
    }
    /** funcion que se implementa en clases hijas**/
    public abstract void menu();
}
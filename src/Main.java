import java.sql.*;
import java.util.Scanner;

public class Main {

    static final String URL = "jdbc:oracle:thin:@localhost:1521/xe";
    static final String USER = "USUARIO";
    static final String PASS = "ribera";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {

            int opcion;

            do {
                System.out.println("\n--- MENU ---");
                System.out.println("1. Insertar incidencia");
                System.out.println("2. Mostrar todas");
                System.out.println("3. Mostrar por ciclista");
                System.out.println("0. Salir");
                System.out.print("Opcion: ");
                opcion = sc.nextInt();

                switch (opcion) {
                    case 1:
                        insertarIncidencia(conn, sc);
                        break;
                    case 2:
                        mostrarTodas(conn);
                        break;
                    case 3:
                        mostrarPorCiclista(conn, sc);
                        break;
                }

            } while (opcion != 0);

        } catch (SQLException e) {
            System.out.println("Error conexion: " + e.getMessage());
        }
    }

    // A) INSERTAR INCIDENCIA
    public static void insertarIncidencia(Connection conn, Scanner sc) {
        try {
            conn.setAutoCommit(false);

            System.out.print("ID ciclista: ");
            int idCiclista = sc.nextInt();

            System.out.print("Numero etapa: ");
            int etapa = sc.nextInt();

            sc.nextLine();
            System.out.print("Tipo incidencia: ");
            String tipo = sc.nextLine();

            // Verificar ciclista
            PreparedStatement checkCiclista = conn.prepareStatement(
                    "SELECT COUNT(*) FROM ciclista WHERE id_ciclista = ?");
            checkCiclista.setInt(1, idCiclista);
            ResultSet rs1 = checkCiclista.executeQuery();
            rs1.next();

            if (rs1.getInt(1) == 0) {
                System.out.println(" El ciclista no existe");
                conn.rollback();
                return;
            }

            // Verificar etapa
            PreparedStatement checkEtapa = conn.prepareStatement(
                    "SELECT COUNT(*) FROM etapa WHERE numero = ?");
            checkEtapa.setInt(1, etapa);
            ResultSet rs2 = checkEtapa.executeQuery();
            rs2.next();

            if (rs2.getInt(1) == 0) {
                System.out.println("La etapa no existe");
                conn.rollback();
                return;
            }

            // Insertar
            PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO incidencia (id_ciclista, numero_etapa, tipo) VALUES (?, ?, ?)");
            insert.setInt(1, idCiclista);
            insert.setInt(2, etapa);
            insert.setString(3, tipo);

            insert.executeUpdate();

            conn.commit();
            System.out.println("Incidencia insertada");

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ===============================
    // B) MOSTRAR TODAS (JOIN)
    // ===============================
    public static void mostrarTodas(Connection conn) {
        String sql = """
                SELECT i.id_incidencia, c.nombre, i.numero_etapa, i.tipo
                FROM incidencia i
                JOIN ciclista c ON i.id_ciclista = c.id_ciclista
                ORDER BY i.id_incidencia
                """;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println("[" + rs.getInt(1) + "] "
                        + rs.getString(2) + " – Etapa "
                        + rs.getInt(3) + " – "
                        + rs.getString(4));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ===============================
    // C) POR CICLISTA
    // ===============================
    public static void mostrarPorCiclista(Connection conn, Scanner sc) {
        System.out.print("ID ciclista: ");
        int id = sc.nextInt();

        String sql = """
                SELECT i.id_incidencia, i.numero_etapa, i.tipo
                FROM incidencia i
                WHERE i.id_ciclista = ?
                ORDER BY i.numero_etapa
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("[" + rs.getInt(1) + "] Etapa "
                        + rs.getInt(2) + " – "
                        + rs.getString(3));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
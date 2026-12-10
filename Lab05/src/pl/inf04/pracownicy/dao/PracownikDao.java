package pl.inf04.pracownicy.dao;

import pl.inf04.pracownicy.model.Pracownik;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PracownikDao {
    private static final String DB_URL = "jdbc:sqlite:pracownicy.db";

    private Connection polacz() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void utworzTabele() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS pracownicy (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    imie TEXT NOT NULL,
                    nazwisko TEXT NOT NULL,
                    stanowisko TEXT NOT NULL,
                    staz_lat INTEGER NOT NULL DEFAULT 0
                )
                """;
        try (Connection conn = polacz();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public List<Pracownik> pobierzWszystkich() throws SQLException {
        String sql = "SELECT id, imie, nazwisko, stanowisko, staz_lat FROM pracownicy ORDER BY id ASC";
        List<Pracownik> lista = new ArrayList<>();
        try (Connection conn = polacz();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pracownik(
                        rs.getInt("id"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("stanowisko"),
                        rs.getInt("staz_lat")
                ));
            }
        }
        return lista;
    }

    public void dodaj(Pracownik pracownik) throws SQLException {
        String sql = "INSERT INTO pracownicy (imie, nazwisko, stanowisko, staz_lat) VALUES (?, ?, ?, ?)";
        try (Connection conn = polacz();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pracownik.getImie());
            pstmt.setString(2, pracownik.getNazwisko());
            pstmt.setString(3, pracownik.getStanowisko());
            pstmt.setInt(4, pracownik.getStazLat());
            pstmt.executeUpdate();
        }
    }

    public void aktualizuj(Pracownik pracownik) throws SQLException {
        if (pracownik.getId() == null) {
            throw new SQLException("Brak ID pracownika do aktualizacji.");
        }
        String sql = "UPDATE pracownicy SET imie = ?, nazwisko = ?, stanowisko = ?, staz_lat = ? WHERE id = ?";
        try (Connection conn = polacz();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pracownik.getImie());
            pstmt.setString(2, pracownik.getNazwisko());
            pstmt.setString(3, pracownik.getStanowisko());
            pstmt.setInt(4, pracownik.getStazLat());
            pstmt.setInt(5, pracownik.getId());
            pstmt.executeUpdate();
        }
    }

    public void usun(int id) throws SQLException {
        String sql = "DELETE FROM pracownicy WHERE id = ?";
        try (Connection conn = polacz();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
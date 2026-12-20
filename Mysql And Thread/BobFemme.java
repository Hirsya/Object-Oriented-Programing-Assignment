import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BobFemme {
    private static final String URL  = "jdbc:mysql://localhost:3306/HirsyaPBO";
    private static final String USER = "hirsya";
    private static final String PASS = "tori";

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    static boolean register(String username, String password) {
        String sqlAcc  = "INSERT INTO accounts(username, password) VALUES (?, ?)";
        String sqlStat = "INSERT INTO stats(account_id) VALUES (?)";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlAcc, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.executeUpdate();

                int id;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return false;
                    }
                    id = keys.getInt(1);
                }

                try (PreparedStatement ps2 = conn.prepareStatement(sqlStat)) {
                    ps2.setInt(1, id);
                    ps2.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    static int login(String username, String password) {
        String sql = "SELECT id FROM accounts WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    static class Stats {
        long clicks;
        int clickPower;
        int autoPerSec;
        boolean confirmUpgrade = true;
        boolean showFeedback = true;
    }

    static Stats loadStats(int accountId) {
        String sql = "SELECT clicks, click_power, auto_per_sec, confirm_upgrade, show_feedback FROM stats WHERE account_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Stats s = new Stats();
                    s.clicks = rs.getLong("clicks");
                    s.clickPower = rs.getInt("click_power");
                    s.autoPerSec = rs.getInt("auto_per_sec");
                    s.confirmUpgrade = rs.getBoolean("confirm_upgrade");
                    s.showFeedback = rs.getBoolean("show_feedback");
                    return s;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    static boolean saveStats(int accountId, long clicks, int clickPower, int autoPerSec,
                             boolean confirmUpgrade, boolean showFeedback) {
        String sql = "UPDATE stats SET clicks = ?, click_power = ?, auto_per_sec = ?, confirm_upgrade = ?, show_feedback = ? WHERE account_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clicks);
            ps.setInt(2, clickPower);
            ps.setInt(3, autoPerSec);
            ps.setBoolean(4, confirmUpgrade);
            ps.setBoolean(5, showFeedback);
            ps.setInt(6, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    static List<String[]> leaderboard(int limit) {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT a.username, s.clicks FROM accounts a "
                   + "JOIN stats s ON s.account_id = a.id "
                   + "ORDER BY s.clicks DESC LIMIT ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("username"),
                            String.valueOf(rs.getLong("clicks"))
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

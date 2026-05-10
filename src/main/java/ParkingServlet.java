package Servlets;

import db.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/parking")
public class ParkingServlet extends HttpServlet {

    private static final int TOTAL_SPACES = 10;

    // Runs when the page is opened — loads all records and shows the page
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<Map<String, String>> records = getAllRecords();
        int parkedCount = countParked();

        req.setAttribute("records", records);
        req.setAttribute("available", TOTAL_SPACES - parkedCount);
        req.setAttribute("total", TOTAL_SPACES);

        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    // Runs when a form is submitted — handles Add or Remove
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            String plate = req.getParameter("plate").trim().toUpperCase();
            String owner = req.getParameter("owner").trim();
            String type  = req.getParameter("type");
            String slot  = req.getParameter("slot");

            if (!plate.isEmpty() && !owner.isEmpty()
                    && !isAlreadyParked(plate) && countParked() < TOTAL_SPACES) {

                String sql = "INSERT INTO parking_records (plate, owner, type, slot, status) "
                        + "VALUES (?, ?, ?, ?, 'Parked')";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, plate);
                    ps.setString(2, owner);
                    ps.setString(3, type);
                    ps.setString(4, slot);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        } else if ("remove".equals(action)) {
            String plate = req.getParameter("plate").trim();
            String sql = "UPDATE parking_records SET status = 'Removed' "
                    + "WHERE plate = ? AND status = 'Parked'";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plate);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // After add or remove, go back to the main page
        resp.sendRedirect(req.getContextPath() + "/parking");
    }

    // Get all records from the database
    private List<Map<String, String>> getAllRecords() {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT plate, owner, type, slot, status FROM parking_records ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                row.put("plate",  rs.getString("plate"));
                row.put("owner",  rs.getString("owner"));
                row.put("type",   rs.getString("type"));
                row.put("slot",   rs.getString("slot"));
                row.put("status", rs.getString("status"));
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private boolean isAlreadyParked(String plate) {
        String sql = "SELECT id FROM parking_records WHERE plate = ? AND status = 'Parked'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plate);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int countParked() {
        String sql = "SELECT COUNT(*) FROM parking_records WHERE status = 'Parked'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
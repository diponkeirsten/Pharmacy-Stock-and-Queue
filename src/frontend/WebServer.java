package frontend;

import backend.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebServer {
    private static final String ADMIN_EMAIL = "admin@pharmacy.com";
    private static final String ADMIN_PASS = "admin123";
    private final PharmacyApp app;

    public WebServer(PharmacyApp app) {
        this.app = app;
    }

    public static void main(String[] args) throws IOException {
        PharmacyApp app = new PharmacyApp("data");
        WebServer web = new WebServer(app);
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", web::handlePage);
        server.createContext("/api/state", web::handleState);
        server.createContext("/api/action", web::handleAction);
        server.setExecutor(null);
        server.start();
        System.out.println("Pharmacy System running at http://localhost:8080");
    }

    private void handlePage(HttpExchange ex) throws IOException {
        Path html = Path.of("src", "frontend", "index.html");
        byte[] bytes = Files.readAllBytes(html);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void handleState(HttpExchange ex) throws IOException {
        try {
            Map<String, String> q = parseParams(ex.getRequestURI().getRawQuery());
            String role = q.getOrDefault("role", "guest");
            String cname = q.getOrDefault("cname", "");
            String ccontact = q.getOrDefault("ccontact", "");

            StringBuilder json = new StringBuilder("{");
            json.append("\"availableMedicines\":").append(medicinesJson(app.listAvailableMedicines())).append(",");
            json.append("\"openSlots\":").append(slotsJson(app.listOpenSlots())).append(",");
            json.append("\"allSlots\":").append(slotsJson(app.listAllSlots())).append(",");

            String mine = "[]";
            if (!cname.isBlank() && !ccontact.isBlank()) {
                mine = appointmentsJson(app.listMyAppointments(cname, ccontact));
            }
            json.append("\"myAppointments\":").append(mine).append(",");

            if ("admin".equals(role)) {
                app.loginAdmin(ADMIN_EMAIL, ADMIN_PASS);
                json.append("\"staff\":").append(stringsJson(app.viewStaff())).append(",");
                app.logout();
            } else {
                json.append("\"staff\":[],");
            }

            if ("staff".equals(role)) {
                String sname = q.getOrDefault("sname", "");
                String spass = q.getOrDefault("spass", "");
                if (!sname.isBlank() && !spass.isBlank()) {
                    app.loginStaff(sname, spass);
                    json.append("\"medicines\":").append(medicinesJson(app.listMedicines())).append(",");
                    json.append("\"appointments\":").append(appointmentsJson(app.listAppointments())).append(",");
                    json.append("\"walkIns\":").append(walkInsJson(app.listWalkIns())).append(",");
                    json.append("\"reports\":").append(stringsJson(app.viewReports()));
                    app.logout();
                } else {
                    json.append("\"medicines\":[],\"appointments\":[],\"walkIns\":[],\"reports\":[]");
                }
            } else {
                json.append("\"medicines\":[],\"appointments\":[],\"walkIns\":[],\"reports\":[]");
            }

            json.append("}");
            sendJson(ex, 200, json.toString());
        } catch (Exception e) {
            app.logout();
            sendJson(ex, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private void handleAction(HttpExchange ex) throws IOException {
        try {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> p = parseParams(body);
            String action = p.getOrDefault("action", "");

            switch (action) {
                case "loginAdmin":
                    app.loginAdmin(p.get("email"), p.get("password"));
                    app.logout();
                    break;
                
                case "loginStaff":
                    app.loginStaff(p.get("name"), p.get("password"));
                    app.logout();
                    break;

                case "registerStaff":
                    app.loginAdmin(ADMIN_EMAIL, ADMIN_PASS);
                    app.registerStaff(p.get("name"), p.get("password"));
                    app.logout();
                    break;

                case "removeStaff":
                    app.loginAdmin(ADMIN_EMAIL, ADMIN_PASS);
                    app.removeStaff(p.get("name"));
                    app.logout();
                    break;

                case "addMedicine":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.addMedicine(p.get("name"), p.get("brand"), p.get("dosage"),
                            Integer.parseInt(p.get("quantity")), LocalDate.parse(p.get("expiry")));
                    app.logout();
                    break;

                case "editMedicine":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.editMedicine(p.get("id"), p.get("name"), p.get("brand"), p.get("dosage"),
                            Integer.parseInt(p.get("quantity")), LocalDate.parse(p.get("expiry")));
                    app.logout();
                    break;

                case "deleteMedicine":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.deleteMedicine(p.get("id"));
                    app.logout();
                    break;

                case "openSlot":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.openSlot(LocalDate.parse(p.get("date")), LocalTime.parse(p.get("time")));
                    app.logout();
                    break;

                case "bookAppointment":
                    app.bookAppointment(p.get("name"), p.get("contact"), p.get("medicine"), p.get("brand"),
                            p.get("dosage"), Integer.parseInt(p.get("quantity")),
                            LocalDate.parse(p.get("date")), LocalTime.parse(p.get("time")));
                    break;

                case "updateAppointment":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.updateAppointmentStatus(Integer.parseInt(p.get("number")), p.get("status"));
                    app.logout();
                    break;

                case "registerWalkIn":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.registerWalkIn(p.get("type"), p.get("name"), p.get("contact"), p.get("medicine"),
                            p.get("brand"), p.get("dosage"), Integer.parseInt(p.get("quantity")));
                    app.logout();
                    break;

                case "updateWalkIn":
                    app.loginStaff(p.get("sname"), p.get("spass"));
                    app.updateWalkInStatus(Integer.parseInt(p.get("queueNumber")), p.get("status"));
                    app.logout();
                    break;
                    
                default:
                    throw new IllegalArgumentException("Unknown action.");
            }
            sendJson(ex, 200, "{\"ok\":true}");
        } catch (Exception e) {
            app.logout();
            sendJson(ex, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private String medicinesJson(List<Medicine> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Medicine m = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"id\":\"").append(esc(m.getMedicineID())).append("\",")
              .append("\"name\":\"").append(esc(m.getMedicineName())).append("\",")
              .append("\"brand\":\"").append(esc(m.getBrand())).append("\",")
              .append("\"dosage\":\"").append(esc(m.getDosage())).append("\",")
              .append("\"quantity\":").append(m.getQuantity()).append(",")
              .append("\"expiry\":\"").append(m.getExpirationDate()).append("\"}");
        }
        return sb.append("]").toString();
    }

    private String slotsJson(List<LocalDateTime> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(list.get(i).toString()).append("\"");
        }
        return sb.append("]").toString();
    }

    private String appointmentsJson(List<Appointment> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"number\":").append(i + 1).append(",")
              .append("\"customerName\":\"").append(esc(a.getCustomerName())).append("\",")
              .append("\"contact\":\"").append(esc(a.getContact())).append("\",")
              .append("\"medicineName\":\"").append(esc(a.getMedicineName())).append("\",")
              .append("\"brand\":\"").append(esc(a.getBrand())).append("\",")
              .append("\"dosage\":\"").append(esc(a.getDosage())).append("\",")
              .append("\"quantity\":").append(a.getQuantity()).append(",")
              .append("\"date\":\"").append(a.getPickupDate()).append("\",")
              .append("\"time\":\"").append(a.getPickupTime()).append("\",")
              .append("\"status\":\"").append(esc(a.getStatus())).append("\",")
              .append("\"nextStatus\":\"").append(esc(a.getNextStatus() == null ? "" : a.getNextStatus())).append("\"}");
        }
        return sb.append("]").toString();
    }

    private String walkInsJson(List<WalkInQueue> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            WalkInQueue w = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"queueNumber\":").append(w.getQueueNumber()).append(",")
              .append("\"type\":\"").append(esc(w.getCustomerType())).append("\",")
              .append("\"name\":\"").append(esc(w.getCustomerName())).append("\",")
              .append("\"contact\":\"").append(esc(w.getContact())).append("\",")
              .append("\"medicine\":\"").append(esc(w.getMedicineName())).append("\",")
              .append("\"brand\":\"").append(esc(w.getBrand())).append("\",")
              .append("\"dosage\":\"").append(esc(w.getDosage())).append("\",")
              .append("\"quantity\":").append(w.getQuantity()).append(",")
              .append("\"status\":\"").append(esc(w.getQueueStatus())).append("\"}");
        }
        return sb.append("]").toString();
    }

    private String stringsJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(esc(list.get(i))).append("\"");
        }
        return sb.append("]").toString();
    }

    private Map<String, String> parseParams(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
}

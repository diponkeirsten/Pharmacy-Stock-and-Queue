package backend;

public interface ReportRule {
    String getName();

    boolean matches(Medicine medicine);
}

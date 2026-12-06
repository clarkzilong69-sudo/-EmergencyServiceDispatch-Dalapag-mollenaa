public class Incident {

    private String incidentID;
    private String reporter;
    private String location;
    private int priority;
    private String status;

    public Incident(String incidentID, String reporter,
                    String location, int priority) {

        this.incidentID = incidentID;
        this.reporter = reporter;
        this.location = location;
        this.priority = priority;
        this.status = "Pending";
    }

    public String getIncidentID() {
        return incidentID;
    }

    public String getReporter() {
        return reporter;
    }
    public String getLocation() {
        return location;
    }

    public int getPriority() {
        return priority;
    }
 public String getPriorityName() {

        switch (priority) {
            case 1:
                return "High";

            case 2:
                return "Medium";

            case 3:
                return "Low";

            default:
                return "Unknown";
        }
    }
  public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

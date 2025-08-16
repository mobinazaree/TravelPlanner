package ir.shariaty.travelplanner.models;

import java.io.Serializable;

public class Trip implements Serializable {
    private String destination;
    private String startDate;
    private String endDate;
    private String documentUri;

    public Trip() { }

    public Trip (String destination, String startDate, String endDate, String documentUri) {
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.documentUri = documentUri;
    }

    public String getDestination() {
        return destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getDocumentUri() {
        return documentUri;
    }
}

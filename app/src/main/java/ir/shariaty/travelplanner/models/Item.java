package ir.shariaty.travelplanner.models;

public class Item {
    private String name;
    private boolean done;

    public Item(String name) {
        this.name = name;
        this.done = false;
    }

    public String getName() { return name; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}


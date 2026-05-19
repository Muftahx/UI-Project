package halisaha.model;

import java.time.LocalDate;

public class Team {
    private int id;
    private String name;
    private String color;
    private LocalDate createdAt;

    public Team() { }

    public Team(int id, String name, String color, LocalDate createdAt) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return name; }
}

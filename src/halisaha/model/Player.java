package halisaha.model;

public class Player {
    private int id;
    private String fullName;
    private String phone;
    private String position;
    private int skillRating;
    private String notes;

    public Player() { }

    public Player(int id, String fullName, String phone, String position, int skillRating, String notes) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.position = position;
        this.skillRating = skillRating;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public int getSkillRating() { return skillRating; }
    public void setSkillRating(int skillRating) { this.skillRating = skillRating; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return fullName + " (" + position + ")";
    }
}

package exrc.atelier_formation.model;

public class Student {
    private String id;
    private String name;
    private float moyenne;
    private String formationId;

    public Student(String id, String name, float moyenne, String formationId) {
        this.id = id;
        this.name = name;
        this.moyenne = moyenne;
        this.formationId = formationId;
    }

    // getters & setters
    public String getId() { return id; }
    public String getName() { return name; }
    public float getMoyenne() { return moyenne; }
    public String getFormationId() { return formationId; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMoyenne(float moyenne) { this.moyenne = moyenne; }
    public void setFormationId(String formationId) { this.formationId = formationId; }
}

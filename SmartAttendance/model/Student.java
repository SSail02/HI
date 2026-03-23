package SmartAttendance.model;

/**
 * Student entity extending the base Person model.
 */
public class Student extends Person {
    private String course;
    private String department;

    public Student() {
    }

    public Student(int id, String name, String email, String course, String department) {
        super(id, name, email);
        this.course = course;
        this.department = department;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + course + ")";
    }
}

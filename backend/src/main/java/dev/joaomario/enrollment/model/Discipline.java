package dev.joaomario.enrollment.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("disciplines")
public class Discipline {

    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String name;
    private int credits;
    private String courseId;

    protected Discipline() {
    }

    public Discipline(String code, String name, int credits, String courseId) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.courseId = courseId;
    }

    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}

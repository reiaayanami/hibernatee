package com.example;

import jakarta.persistence.*;

/**
 * @ManyToOne — тип зв’язку в об’єктному світі
 *
 * @JoinColumn(name="group_id") — каже: FK колонка називається group_id
 *
 * optional=false + nullable=false — студент не може існувати без групи (у цьому прикладі)
 */

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /**
     * ManyToOne = "багато студентів належать одній групі"
     *
     * ВАЖЛИВО:
     * - FK реально лежить в таблиці students як колонка group_id
     * - тому Student є OWNING SIDE (власник зв’язку)
     *
     * LAZY:
     * - при завантаженні Student група НЕ дістанеться одразу
     * - Hibernate поставить proxy і зробить SELECT лише коли ти викличеш getGroup()
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    public Student() {}

    public Student(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }

    public Group getGroup() { return group; }
    public void setGroup(Group group) { this.group = group; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "'}";
    }
}
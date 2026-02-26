package com.example;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * mappedBy="group" — “FK лежить в Student.group, я лише дзеркало”
 *
 * cascade=ALL — коли зберігаємо Group, автоматично збережуться її Students
 * (це зручно для демо; в реальних проектах cascade ставлять обережно)
 *
 * orphanRemoval=false — у цьому проєкті ми не демонструємо orphanRemoval (буде в Project E)
 */

@Entity
@Table(name = "groups")
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /**
     * OneToMany = "одна група має багато студентів"
     *
     * mappedBy = "group"
     * Це означає:
     * - Hibernate НЕ створює окремий FK на стороні Group
     * - зв’язок керується полем Student.group
     *
     * Чому це важливо?
     * - Якщо прибрати mappedBy, Hibernate подумає, що це окремий зв’язок
     *   і створить додаткову join-table або інший механізм.
     *
     * LAZY:
     * - список студентів не вантажиться відразу.
     */
    @OneToMany(mappedBy = "group", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Student> students = new ArrayList<>();

    public Group() {}
    public Group(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public List<Student> getStudents() { return students; }

    /**
     * Дуже важливий helper-method.
     * Він гарантує синхронність двох сторін зв’язку.
     *
     * Якщо ти зробиш тільки students.add(s),
     * але не поставиш s.setGroup(this),
     * Hibernate не оновить FK (бо owning side — Student).
     */
    public void addStudent(Student s) {
        students.add(s);
        s.setGroup(this);
    }

    @Override
    public String toString() {
        return "Group{id=" + id + ", name='" + name + "'}";
    }
}
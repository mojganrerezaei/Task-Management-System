package com.task.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
// --- NEW: Added uniqueConstraints to ensure DB-level integrity ---
@Table(name = "projects", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_project_name_owner",
                columnNames = {"name", "owner_id"}
        )
})
public class Project extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    // --- NEW: Added Bidirectional OneToMany mapping with Cascade Delete support ---
    // 'mappedBy = "project"' tells Hibernate that the foreign key mapping is already defined
    // in the Task entity via the 'project' field.
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();


}

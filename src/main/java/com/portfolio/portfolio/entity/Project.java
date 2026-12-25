package com.portfolio.portfolio.entity;

import jakarta.persistence.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project")
@Getter
@Setter
@NoArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(nullable = false, columnDefinition = "text")
    private String image;

    @Column(nullable = false)
    private String category;

    @ElementCollection
    @CollectionTable(name = "project_tag", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "display_order")
    @Column(name = "tag", nullable = false)
    private List<String> tags = new ArrayList<>();

    @Column(nullable = false, columnDefinition = "text")
    private String github;

    @Column(nullable = false, columnDefinition = "text")
    private String demo;

    @Column(nullable = false)
    private String platform;

    @Convert(converter = YearMonthConverter.class)
    @Column(name = "start_date", nullable = false)
    private YearMonth start;

    /** Vide si le projet est en cours. */
    @Convert(converter = YearMonthConverter.class)
    @Column(name = "end_date")
    private YearMonth end;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}

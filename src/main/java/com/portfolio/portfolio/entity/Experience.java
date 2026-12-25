package com.portfolio.portfolio.entity;

import jakarta.persistence.*;
import java.time.YearMonth;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "experience")
@Getter
@Setter
@NoArgsConstructor
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String position;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false, columnDefinition = "text")
    private String url;

    @Column(nullable = false, columnDefinition = "text")
    private String logo;

    @Column(nullable = false)
    private String color;

    @Convert(converter = YearMonthConverter.class)
    @Column(name = "start_date", nullable = false)
    private YearMonth start;

    /** Vide si le poste est en cours. */
    @Convert(converter = YearMonthConverter.class)
    @Column(name = "end_date")
    private YearMonth end;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}

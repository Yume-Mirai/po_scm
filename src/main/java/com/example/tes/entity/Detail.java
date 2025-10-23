package com.example.tes.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "tm_detail")
@Data
@ToString(exclude = "header")
public class Detail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_number", nullable = false)
    private Header header;
    
    @Column(name = "part_no", length = 50)
    private String partNo;
    
    @Column(name = "part_name", length = 100)
    private String partName;
    
    @Column(name = "qty")
    private Integer qty;
    
    @Column(name = "unit", length = 20)
    private String unit;
    
    @Column(name = "price")
    private Double price;
}
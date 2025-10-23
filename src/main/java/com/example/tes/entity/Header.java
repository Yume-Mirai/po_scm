package com.example.tes.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tm_header")
@Data
public class Header {
    
    @Id
    @Column(name = "po_number", length = 50)
    private String poNumber;
    
    @Column(name = "po_date")
    private LocalDate poDate;
    
    @Column(name = "buyer_name", length = 100)
    private String buyerName;
    
    @Column(name = "buyer_addr", length = 200)
    private String buyerAddr;
    
    @OneToMany(mappedBy = "header", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Detail> details = new ArrayList<>();
    
    public void addDetail(Detail detail) {
        details.add(detail);
        detail.setHeader(this);
    }
}
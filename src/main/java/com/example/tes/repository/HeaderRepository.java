package com.example.tes.repository;

import com.example.tes.entity.Header;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HeaderRepository extends JpaRepository<Header, String> {
}

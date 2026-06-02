package com.example.backend.repository;

import com.example.backend.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Page<Expense> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
        String title, String category, Pageable pageable);

    Page<Expense> findByCategoryIgnoreCase(String category, Pageable pageable);

    @Query("SELECT DISTINCT e.category FROM Expense e ORDER BY e.category")
    List<String> findDistinctCategories();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
    Double getTotalAmount();

    @Query("SELECT COALESCE(AVG(e.amount), 0) FROM Expense e")
    Double getAverageAmount();

    @Query("SELECT COALESCE(MAX(e.amount), 0) FROM Expense e")
    Double getHighestAmount();

    @Query("SELECT COUNT(e) FROM Expense e")
    Long getTotalCount();
}

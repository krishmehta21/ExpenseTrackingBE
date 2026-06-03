package com.example.backend.service;

import com.example.backend.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ExpenseService {
    Expense saveExpense(Expense expense);
    List<Expense> getAllExpenses();
    Page<Expense> getExpensesPaginated(Pageable pageable);
    Page<Expense> searchExpenses(String query, Pageable pageable);
    Page<Expense> getExpensesByCategory(String category, Pageable pageable);
    Expense getExpenseById(Long id);
    Expense updateExpense(Long id, Expense expense);
    void deleteExpense(Long id);
    List<String> getCategories();
    Map<String, Object> getStats();
}

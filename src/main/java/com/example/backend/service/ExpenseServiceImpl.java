package com.example.backend.service;

import com.example.backend.entity.Expense;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Override
    public Expense saveExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    @Override
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    @Override
    public Page<Expense> getExpensesPaginated(Pageable pageable) {
        return expenseRepository.findAll(pageable);
    }

    @Override
    public Page<Expense> searchExpenses(String query, Pageable pageable) {
        return expenseRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            query, query, pageable);
    }

    @Override
    public Page<Expense> getExpensesByCategory(String category, Pageable pageable) {
        return expenseRepository.findByCategoryIgnoreCase(category, pageable);
    }

    @Override
    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
    }

    @Override
    public Expense updateExpense(Long id, Expense expense) {
        Expense existing = getExpenseById(id);
        existing.setTitle(expense.getTitle());
        existing.setCategory(expense.getCategory());
        existing.setAmount(expense.getAmount());
        existing.setExpenseDate(expense.getExpenseDate());
        existing.setNotes(expense.getNotes());
        return expenseRepository.save(existing);
    }

    @Override
    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense not found with id: " + id);
        }
        expenseRepository.deleteById(id);
    }

    @Override
    public List<String> getCategories() {
        return expenseRepository.findDistinctCategories();
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", expenseRepository.getTotalCount());
        stats.put("totalAmount", expenseRepository.getTotalAmount());
        stats.put("averageAmount", expenseRepository.getAverageAmount());
        stats.put("highestAmount", expenseRepository.getHighestAmount());
        return stats;
    }
}

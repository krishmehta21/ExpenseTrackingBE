package com.example.backend.service;

import com.example.backend.entity.Expense;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private Expense expense1;
    private Expense expense2;

    @BeforeEach
    void setUp() {
        expense1 = new Expense(1L, "Team Lunch", "Food", 85.50, LocalDate.of(2025, 6, 1), "Monthly lunch");
        expense2 = new Expense(2L, "Taxi Ride", "Transport", 25.00, LocalDate.of(2025, 6, 2), "Airport trip");
    }

    @Test
    @DisplayName("Should save expense successfully")
    void saveExpense_Success() {
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense1);

        Expense saved = expenseService.saveExpense(expense1);

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Team Lunch");
        assertThat(saved.getAmount()).isEqualTo(85.50);
        verify(expenseRepository, times(1)).save(expense1);
    }

    @Test
    @DisplayName("Should return all expenses")
    void getAllExpenses_Success() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(expense1, expense2));

        List<Expense> expenses = expenseService.getAllExpenses();

        assertThat(expenses).hasSize(2);
        assertThat(expenses.get(0).getTitle()).isEqualTo("Team Lunch");
        assertThat(expenses.get(1).getTitle()).isEqualTo("Taxi Ride");
    }

    @Test
    @DisplayName("Should return paginated expenses")
    void getExpensesPaginated_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Expense> page = new PageImpl<>(Arrays.asList(expense1, expense2), pageable, 2);
        when(expenseRepository.findAll(pageable)).thenReturn(page);

        Page<Expense> result = expenseService.getExpensesPaginated(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should search expenses by query")
    void searchExpenses_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Expense> page = new PageImpl<>(List.of(expense1), pageable, 1);
        when(expenseRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            "lunch", "lunch", pageable)).thenReturn(page);

        Page<Expense> result = expenseService.searchExpenses("lunch", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Team Lunch");
    }

    @Test
    @DisplayName("Should get expense by ID")
    void getExpenseById_Success() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense1));

        Expense found = expenseService.getExpenseById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
        assertThat(found.getTitle()).isEqualTo("Team Lunch");
    }

    @Test
    @DisplayName("Should throw exception when expense not found by ID")
    void getExpenseById_NotFound() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getExpenseById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Expense not found with id: 99");
    }

    @Test
    @DisplayName("Should update expense successfully")
    void updateExpense_Success() {
        Expense updated = new Expense(null, "Updated Lunch", "Food", 100.00, LocalDate.of(2025, 6, 3), "Updated notes");
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense1));
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense1);

        Expense result = expenseService.updateExpense(1L, updated);

        assertThat(result).isNotNull();
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Should delete expense successfully")
    void deleteExpense_Success() {
        when(expenseRepository.existsById(1L)).thenReturn(true);
        doNothing().when(expenseRepository).deleteById(1L);

        expenseService.deleteExpense(1L);

        verify(expenseRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent expense")
    void deleteExpense_NotFound() {
        when(expenseRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> expenseService.deleteExpense(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Expense not found with id: 99");
    }

    @Test
    @DisplayName("Should return distinct categories")
    void getCategories_Success() {
        when(expenseRepository.findDistinctCategories()).thenReturn(Arrays.asList("Food", "Transport"));

        List<String> categories = expenseService.getCategories();

        assertThat(categories).hasSize(2);
        assertThat(categories).containsExactly("Food", "Transport");
    }

    @Test
    @DisplayName("Should return expense statistics")
    void getStats_Success() {
        when(expenseRepository.getTotalCount()).thenReturn(2L);
        when(expenseRepository.getTotalAmount()).thenReturn(110.50);
        when(expenseRepository.getAverageAmount()).thenReturn(55.25);
        when(expenseRepository.getHighestAmount()).thenReturn(85.50);

        Map<String, Object> stats = expenseService.getStats();

        assertThat(stats.get("totalCount")).isEqualTo(2L);
        assertThat(stats.get("totalAmount")).isEqualTo(110.50);
        assertThat(stats.get("averageAmount")).isEqualTo(55.25);
        assertThat(stats.get("highestAmount")).isEqualTo(85.50);
    }
}

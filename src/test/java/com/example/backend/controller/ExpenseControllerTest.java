package com.example.backend.controller;

import com.example.backend.entity.Expense;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.ExpenseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    private ObjectMapper objectMapper;
    private Expense expense1;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        expense1 = new Expense(1L, "Team Lunch", "Food", 85.50, LocalDate.of(2025, 6, 1), "Monthly lunch");
    }

    @Test
    @DisplayName("GET /api/expenses - Should return all expenses")
    void getAllExpenses() throws Exception {
        Expense expense2 = new Expense(2L, "Taxi", "Transport", 25.00, LocalDate.of(2025, 6, 2), "");
        when(expenseService.getAllExpenses()).thenReturn(Arrays.asList(expense1, expense2));

        mockMvc.perform(get("/api/expenses"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title").value("Team Lunch"))
            .andExpect(jsonPath("$[1].title").value("Taxi"));
    }

    @Test
    @DisplayName("GET /api/expenses/{id} - Should return expense by ID")
    void getExpenseById() throws Exception {
        when(expenseService.getExpenseById(1L)).thenReturn(expense1);

        mockMvc.perform(get("/api/expenses/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Team Lunch"))
            .andExpect(jsonPath("$.category").value("Food"))
            .andExpect(jsonPath("$.amount").value(85.50));
    }

    @Test
    @DisplayName("GET /api/expenses/{id} - Should return 404 when not found")
    void getExpenseById_NotFound() throws Exception {
        when(expenseService.getExpenseById(99L))
            .thenThrow(new ResourceNotFoundException("Expense not found with id: 99"));

        mockMvc.perform(get("/api/expenses/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Expense not found with id: 99"));
    }

    @Test
    @DisplayName("POST /api/expenses - Should create expense")
    void createExpense() throws Exception {
        when(expenseService.saveExpense(any(Expense.class))).thenReturn(expense1);

        String json = objectMapper.writeValueAsString(expense1);

        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Team Lunch"))
            .andExpect(jsonPath("$.amount").value(85.50));
    }

    @Test
    @DisplayName("POST /api/expenses - Should return 400 for invalid data")
    void createExpense_InvalidData() throws Exception {
        Expense invalid = new Expense(null, "", "", -5.0, null, "");
        String json = objectMapper.writeValueAsString(invalid);

        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @DisplayName("PUT /api/expenses/{id} - Should update expense")
    void updateExpense() throws Exception {
        when(expenseService.updateExpense(eq(1L), any(Expense.class))).thenReturn(expense1);

        String json = objectMapper.writeValueAsString(expense1);

        mockMvc.perform(put("/api/expenses/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Team Lunch"));
    }

    @Test
    @DisplayName("DELETE /api/expenses/{id} - Should delete expense")
    void deleteExpense() throws Exception {
        doNothing().when(expenseService).deleteExpense(1L);

        mockMvc.perform(delete("/api/expenses/1"))
            .andExpect(status().isNoContent());

        verify(expenseService, times(1)).deleteExpense(1L);
    }

    @Test
    @DisplayName("GET /api/expenses/paginated - Should return paginated results")
    void getExpensesPaginated() throws Exception {
        var page = new PageImpl<>(List.of(expense1), PageRequest.of(0, 10), 1);
        when(expenseService.getExpensesPaginated(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/expenses/paginated?page=0&size=10&sortBy=expenseDate&direction=desc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/expenses/search - Should return search results")
    void searchExpenses() throws Exception {
        var page = new PageImpl<>(List.of(expense1), PageRequest.of(0, 10), 1);
        when(expenseService.searchExpenses(eq("lunch"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/expenses/search?query=lunch"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].title").value("Team Lunch"));
    }

    @Test
    @DisplayName("GET /api/expenses/categories - Should return categories")
    void getCategories() throws Exception {
        when(expenseService.getCategories()).thenReturn(Arrays.asList("Food", "Transport"));

        mockMvc.perform(get("/api/expenses/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0]").value("Food"));
    }

    @Test
    @DisplayName("GET /api/expenses/stats - Should return statistics")
    void getStats() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", 10L);
        stats.put("totalAmount", 500.0);
        stats.put("averageAmount", 50.0);
        stats.put("highestAmount", 150.0);
        when(expenseService.getStats()).thenReturn(stats);

        mockMvc.perform(get("/api/expenses/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCount").value(10))
            .andExpect(jsonPath("$.totalAmount").value(500.0));
    }
}

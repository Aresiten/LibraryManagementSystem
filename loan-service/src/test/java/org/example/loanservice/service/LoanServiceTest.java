package org.example.loanservice.service;

import org.example.common.dto.LoanDTO;
import org.example.loanservice.entity.Loan;
import org.example.loanservice.event.LoanEventPublisher;
import org.example.loanservice.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private LoanEventPublisher loanEventPublisher;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private LoanService loanService;

    private Loan testLoan;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(loanService, "bookServiceUrl", "http://book-service:8081");

        testLoan = Loan.builder()
                .id(1)
                .bookId(1)
                .memberId(1)
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .status("ACTIVE")
                .build();
    }

    @Test
    void testIssueLoan() {
        when(loanRepository.save(any(Loan.class))).thenReturn(testLoan);
        when(loanEventPublisher.publish(any())).thenReturn(true);
        when(restTemplate.postForObject(
                eq("http://book-service:8081/api/books/{id}/decrease?quantity=1"),
                isNull(),
                eq(Void.class),
                eq(1)
        )).thenReturn(null);

        LoanDTO result = loanService.issueLoan(1, 1, LocalDate.now().plusDays(14));

        assertNotNull(result);
        assertEquals(1, result.getBookId());
        assertEquals(1, result.getMemberId());
        verify(restTemplate, times(1)).postForObject(
                eq("http://book-service:8081/api/books/{id}/decrease?quantity=1"),
                isNull(),
                eq(Void.class),
                eq(1)
        );
        verify(loanRepository, times(1)).save(any(Loan.class));
        verify(loanEventPublisher, times(1)).publish(any());
    }

    @Test
    void testReturnLoan() {
        when(loanRepository.findById(1)).thenReturn(Optional.of(testLoan));
        when(loanRepository.save(any(Loan.class))).thenReturn(testLoan);
        when(loanEventPublisher.publish(any())).thenReturn(true);
        when(restTemplate.postForObject(
                eq("http://book-service:8081/api/books/{id}/increase?quantity=1"),
                isNull(),
                eq(Void.class),
                eq(1)
        )).thenReturn(null);

        LoanDTO result = loanService.returnLoan(1);

        assertNotNull(result);
        assertEquals("RETURNED", result.getStatus());
        verify(restTemplate, times(1)).postForObject(
                eq("http://book-service:8081/api/books/{id}/increase?quantity=1"),
                isNull(),
                eq(Void.class),
                eq(1)
        );
        verify(loanRepository, times(1)).save(any(Loan.class));
        verify(loanEventPublisher, times(1)).publish(any());
    }

    @Test
    void testReturnAlreadyReturnedLoan() {
        testLoan.setStatus("RETURNED");
        when(loanRepository.findById(1)).thenReturn(Optional.of(testLoan));

        assertThrows(RuntimeException.class, () -> loanService.returnLoan(1));
        verify(loanRepository, never()).save(any(Loan.class));
        verifyNoInteractions(restTemplate);
        verifyNoInteractions(loanEventPublisher);
    }
}

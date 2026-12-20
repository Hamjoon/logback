package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getStatusManager_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    ContextAwareImpl contextAwareWithContext;

    ContextAwareImpl contextAwareWithoutContext;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock context to return a mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Instance where context is provided
        contextAwareWithContext = new ContextAwareImpl(mockContext, new Object());
        // Instance where context is null (direct constructor call)
        contextAwareWithoutContext = new ContextAwareImpl(null, new Object());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests
        reset(mockContext, mockStatusManager);
    }

    @Test
    void getStatusManager_returnsStatusManagerFromContext_whenContextIsNotNull() {
        // Given – set up in @BeforeEach
        // When
        StatusManager result = contextAwareWithContext.getStatusManager();
        // Then
        assertNotNull(result, "StatusManager should not be null when context is present");
        assertSame(mockStatusManager, result, "Returned StatusManager must be the one provided by the Context");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_returnsNull_whenContextIsNull() {
        // Given – instance created with a null context
        // When
        StatusManager result = contextAwareWithoutContext.getStatusManager();
        // Then
        assertNull(result, "StatusManager should be null when context is null");
        // No interaction with a Context should have occurred
        verifyNoInteractions(mockContext);
    }

    /**
     * Scenario: internal {@code context} is {@code null}.
     * Expectation: {@code getStatusManager()} returns {@code null} and does not touch the mock.
     */
    @Test
    void getStatusManager_whenContextIsNull_returnsNull() {
        // When
        StatusManager result = contextAwareWithoutContext.getStatusManager();
        // Then
        assertNull(result, "StatusManager should be null when Context is null");
        // Verify that no interaction with the Context mock occurred
        verifyNoInteractions(mockContext);
    }

    /**
     * Scenario: a non‑null {@link Context} is present and its {@code getStatusManager()}
     * returns a concrete {@link StatusManager}.
     * Expectation: the same instance is returned.
     */
    @Test
    void getStatusManager_whenContextIsSet_returnsContextStatusManager() {
        // When
        StatusManager result = contextAwareWithContext.getStatusManager();
        // Then
        assertNotNull(result, "StatusManager should not be null when Context is present");
        assertSame(mockStatusManager, result, "Returned StatusManager must be the one provided by the Context");
        // Verify the delegation happened exactly once
        verify(mockContext, times(1)).getStatusManager();
    }

    /**
     * Scenario: a non‑null {@link Context} is present but its {@code getStatusManager()}
     * deliberately returns {@code null}.
     * Expectation: {@code getStatusManager()} propagates the {@code null} result.
     */
    @Test
    void getStatusManager_whenContextIsSetButReturnsNull_returnsNull() {
        // Override the default stub for this specific test
        when(mockContext.getStatusManager()).thenReturn(null);
        // When
        StatusManager result = contextAwareWithContext.getStatusManager();
        // Then
        assertNull(result, "StatusManager should be null when the underlying Context returns null");
        // Verify that the method was still invoked on the Context
        verify(mockContext, times(1)).getStatusManager();
    }
}

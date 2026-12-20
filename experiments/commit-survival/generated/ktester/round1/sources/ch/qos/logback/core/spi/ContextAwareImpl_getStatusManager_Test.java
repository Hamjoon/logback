package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getStatusManager_Test {

    // ----- Mocks & test fixtures ------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // the object that will be used as the “origin” argument; its concrete type is irrelevant
    private final Object origin = new Object();

    // instance under test – will be (re)created in each test case
    private ContextAwareImpl contextAware;

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour for the mock context – can be overridden per‑test if needed
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep tests independent
        reset(mockContext, mockStatusManager);
    }

    /**
     * Supplies the exception types for the parameterised test above.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(NullPointerException.class), Arguments.of(IllegalStateException.class));
    }

    // ----- Tests ----------------------------------------------------------------
    @Test
    void getStatusManager_returnsStatusManager_whenContextIsNotNull() {
        // given: a ContextAwareImpl with a non‑null context
        contextAware = new ContextAwareImpl(mockContext, origin);
        // when: the method under test is invoked
        StatusManager result = contextAware.getStatusManager();
        // then: the status manager supplied by the context is returned
        assertSame(mockStatusManager, result, "Expected the status manager provided by the context to be returned");
        // verify that the context was queried exactly once
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_returnsNull_whenContextIsNull() {
        // given: a ContextAwareImpl constructed with a null context
        contextAware = new ContextAwareImpl(null, origin);
        // when: the method under test is invoked
        StatusManager result = contextAware.getStatusManager();
        // then: the result should be null
        assertNull(result, "Expected null when the internal context is null");
    }

    /**
     * Exception propagation tests.
     *
     * <p>When the underlying {@link Context#getStatusManager()} throws an exception,
     * {@code getStatusManager()} must let the exception bubble up unchanged.
     */
    @ParameterizedTest(name = "getStatusManager() propagates {0}")
    @MethodSource("exceptionProvider")
    void getStatusManager_propagatesException(Class<? extends Throwable> exceptionClass) {
        // given: a context that throws the supplied exception when getStatusManager() is called
        when(mockContext.getStatusManager()).thenThrow(exceptionClass);
        contextAware = new ContextAwareImpl(mockContext, origin);
        // when / then: the same exception type is thrown by the method under test
        Throwable thrown = assertThrows(exceptionClass, () -> contextAware.getStatusManager(), () -> "Expected getStatusManager() to propagate " + exceptionClass.getSimpleName());
        // optional: verify that the context method was indeed invoked
        verify(mockContext, times(1)).getStatusManager();
        // ensure the thrown exception is exactly the one we configured
        assertTrue(exceptionClass.isInstance(thrown));
    }
}

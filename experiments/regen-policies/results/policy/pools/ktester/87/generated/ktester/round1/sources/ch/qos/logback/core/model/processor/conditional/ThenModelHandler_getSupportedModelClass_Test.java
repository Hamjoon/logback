package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock provided by MockitoExtension
    mockContext;

    private ThenModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the handler with the mocked Context before each test
        handler = new ThenModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsThenModelClass() {
        // When
        Class<ThenModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(ThenModel.class, result, "ThenModelHandler should support the ThenModel class");
    }

    /**
     * The method must never return {@code null}.
     */
    @Test
    void getSupportedModelClass_neverReturnsNull() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "Supported model class must not be null");
    }

    /**
     * Repeated calls should return the same {@link Class} instance,
     * confirming idempotence.
     */
    @Test
    void getSupportedModelClass_isIdempotent() {
        // When
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations should return the same Class object");
    }
}

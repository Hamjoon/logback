package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the constructor
    mockContext;

    // instance under test
    SiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context is injected by MockitoExtension
        handler = new SiftModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsSiftModelClass() {
        // GIVEN – the handler is already created in @BeforeEach
        // WHEN
        Class<SiftModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(SiftModel.class, result, "getSupportedModelClass() must return SiftModel.class");
    }

    /**
     * Verify that the returned class is part of the Logback model hierarchy,
     * i.e. it is assignable to {@link Model}.
     */
    @Test
    void getSupportedModelClass_isAssignableToModel() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(Model.class.isAssignableFrom(result), "Returned class should be assignable to ch.qos.logback.core.model.Model");
    }

    /**
     * The method should consistently return the same {@code Class} instance
     * for multiple invocations on the same handler.
     */
    @Test
    void getSupportedModelClass_multipleCallsReturnSameInstance() {
        // WHEN
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // THEN
        assertSame(firstCall, secondCall, "Multiple calls must return the identical Class object (reference equality)");
    }

    /**
     * The fully‑qualified name of the returned class must match the expected
     * {@code ch.qos.logback.core.model.SiftModel}.
     */
    @Test
    void getSupportedModelClass_fullyQualifiedNameMatches() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertEquals("ch.qos.logback.core.model.SiftModel", result.getName(), "Fully qualified class name should match the expected SiftModel name");
    }

    /**
     * Ensure that invoking the method never throws an exception under normal
     * conditions.
     */
    @Test
    void getSupportedModelClass_doesNotThrowException() {
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Calling getSupportedModelClass() should not throw any exception");
    }
}

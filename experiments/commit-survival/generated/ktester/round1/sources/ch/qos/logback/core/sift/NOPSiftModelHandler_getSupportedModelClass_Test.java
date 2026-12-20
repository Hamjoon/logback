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
class NOPSiftModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler constructor
    mockContext;

    // instance under test
    NOPSiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new NOPSiftModelHandler(mockContext);
    }

    @Test
    void shouldReturnSiftModelClass() {
        // When
        Class<SiftModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(SiftModel.class, result, "getSupportedModelClass should return SiftModel.class");
    }

    /**
     * Verify that {@code getSupportedModelClass()} returns the exact {@link SiftModel} class.
     */
    @Test
    void shouldReturnExactSiftModelClass() {
        // When
        Class<SiftModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(SiftModel.class, result, "getSupportedModelClass should return SiftModel.class");
    }

    /**
     * Assert that the returned class is assignable to {@link Model},
     * i.e. {@code Model.class.isAssignableFrom(returnedClass)} must be {@code true}.
     */
    @Test
    void shouldReturnClassAssignableToModel() {
        // When
        Class<SiftModel> result = handler.getSupportedModelClass();
        // Then
        assertTrue(Model.class.isAssignableFrom(result), "The class returned by getSupportedModelClass() must be a subclass of Model");
    }
}

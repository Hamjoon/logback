package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context // mock of the required Context dependency
    mockContext;

    // instance under test
    private ThenModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new ThenModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsThenModelClass() {
        // When
        Class<ThenModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(ThenModel.class, result, "getSupportedModelClass() must return ThenModel.class");
    }

    /**
     * Invoking {@code getSupportedModelClass()} twice on the same instance should return the identical
     * {@link Class} object (reference equality).
     */
    @Test
    void multipleInvocations_returnSameClassReference() {
        // When
        Class<ThenModel> firstCall = handler.getSupportedModelClass();
        Class<ThenModel> secondCall = handler.getSupportedModelClass();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations must return the same Class reference");
    }

    /**
     * The returned class must be exactly {@link ThenModel.class}.
     */
    @Test
    void classIsExactlyThenModel() {
        // When
        Class<?> returned = handler.getSupportedModelClass();
        // Then
        assertTrue(ThenModel.class.equals(returned), "Returned class should be exactly ThenModel.class");
    }

    /**
     * The returned class should be assignable from {@link ThenModel} (i.e. {@code ThenModel.class.isAssignableFrom(returned)}).
     */
    @Test
    void classIsAssignableFromThenModel() {
        // When
        Class<?> returned = handler.getSupportedModelClass();
        // Then
        assertTrue(ThenModel.class.isAssignableFrom(returned), "ThenModel.class should be assignable from the returned class");
    }

    /**
     * The returned class must be a subclass (or the same class) of {@link Model}.
     */
    @Test
    void classIsSubclassOfModel() {
        // When
        Class<?> returned = handler.getSupportedModelClass();
        // Then
        assertTrue(Model.class.isAssignableFrom(returned), "Returned class should be assignable to Model (i.e., be a subclass of Model)");
    }

    /**
     * Ensure the method never returns {@code null}.
     */
    @Test
    void nonNullReturn() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "getSupportedModelClass() must never return null");
    }

    /**
     * The fully qualified name of the returned class must match the expected name.
     */
    @Test
    void classNameMatches() {
        // When
        Class<?> returned = handler.getSupportedModelClass();
        // Then
        assertEquals("ch.qos.logback.core.model.conditional.ThenModel", returned.getName(), "Fully qualified class name should match the expected ThenModel name");
    }
}

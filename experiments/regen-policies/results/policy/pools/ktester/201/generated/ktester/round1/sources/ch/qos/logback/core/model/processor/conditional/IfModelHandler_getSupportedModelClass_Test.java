package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_getSupportedModelClass_Test {

    private Context mockContext;

    private IfModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only stores the Context via its super‑constructor,
        // therefore a simple Mockito mock is sufficient.
        mockContext = mock(Context.class);
        handler = new IfModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsIfModelClass() {
        // When
        Class<IfModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(IfModel.class, result, "getSupportedModelClass should return IfModel.class");
    }

    /**
     * Verify that the method returns the exact {@code IfModel.class} object.
     */
    @Test
    void getSupportedModelClass_returnsExactIfModelClass() {
        Class<IfModel> result = handler.getSupportedModelClass();
        assertNotNull(result, "Returned class must not be null");
        assertEquals(IfModel.class, result, "getSupportedModelClass should return the exact IfModel.class");
    }

    /**
     * Ensure the method never returns {@code null}.
     */
    @Test
    void getSupportedModelClass_isNeverNull() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotNull(result, "The Class object returned must be non‑null");
    }

    /**
     * The returned class must be assignable to the generic {@link Model} type.
     */
    @Test
    void getSupportedModelClass_isAssignableToModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(result), "IfModel should be assignable to the generic Model class");
    }

    /**
     * Repeated calls must return the same {@link Class} instance (reference equality).
     */
    @Test
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        assertSame(firstCall, secondCall, "Subsequent invocations should return the identical Class object");
    }

    /**
     * The method must not mistakenly return a different model class such as WhenModel.
     */
    @Test
    void getSupportedModelClass_isNotAnotherModelClass() {
        Class<?> result = handler.getSupportedModelClass();
        // Example of another model class that must NOT be returned.
        // We use reflection to avoid a hard compile‑time dependency on WhenModel.
        String whenModelClassName = "ch.qos.logback.core.model.conditional.WhenModel";
        try {
            Class<?> whenModelClass = Class.forName(whenModelClassName);
            assertNotEquals(whenModelClass, result, "Returned class must not be WhenModel (or any other unexpected class)");
        } catch (ClassNotFoundException e) {
            // If WhenModel is not on the classpath, the test is still valid – we just
            // assert that the result is not equal to a non‑existent class.
            assertNotEquals(whenModelClassName, result.getName(), "Returned class name should not match WhenModel's fully qualified name");
        }
    }

    /**
     * The simple name of the returned class must be exactly "IfModel".
     */
    @Test
    void getSupportedModelClass_hasCorrectSimpleName() {
        Class<?> result = handler.getSupportedModelClass();
        assertEquals("IfModel", result.getSimpleName(), "The simple name of the returned class should be \"IfModel\"");
    }
}

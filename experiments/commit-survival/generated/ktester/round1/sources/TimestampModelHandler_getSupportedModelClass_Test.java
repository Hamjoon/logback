package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler
    mockContext;

    // instance under test
    TimestampModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test, injecting the mocked Context
        handler = new TimestampModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsTimestampModelClass() {
        // when
        Class<TimestampModel> result = handler.getSupportedModelClass();
        // then
        assertEquals(TimestampModel.class, result, "getSupportedModelClass() should return TimestampModel.class");
    }

    /**
     * Ensure the method never returns null, which would break the contract of ModelHandlerBase.
     */
    @Test
    void getSupportedModelClass_neverReturnsNull() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotNull(result, "Returned class must not be null");
    }

    /**
     * Confirm that the returned value is an instance of java.lang.Class, guaranteeing type safety.
     */
    @Test
    void getSupportedModelClass_returnsInstanceOfClass() {
        Object result = handler.getSupportedModelClass();
        assertTrue(result instanceof Class, "Returned object should be an instance of java.lang.Class");
    }

    /**
     * Check that the fully‑qualified class name of the returned Class object matches the expected model class name.
     */
    @Test
    void getSupportedModelClass_fullyQualifiedNameMatches() {
        Class<?> result = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.TimestampModel", result.getName(), "Fully‑qualified name of the returned class should match TimestampModel");
    }

    /**
     * Confirm that Model.class.isAssignableFrom(returnedClass) is true.
     */
    @Test
    void getSupportedModelClass_isAssignableFromModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(result), "Returned class must be assignable to ch.qos.logback.core.model.Model");
    }

    /**
     * Invoke getSupportedModelClass() twice on the same handler instance and verify reference equality.
     */
    @Test
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple invocations should return the identical Class object");
    }

    /**
     * Ensure that the returned Class is not equal to an unrelated model class (e.g., java.lang.Object).
     */
    @Test
    void getSupportedModelClass_isNotUnrelatedClass() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotEquals(Object.class, result, "Returned class should not be java.lang.Object, proving specificity");
    }

    /**
     * Validate that the returned Class object represents a public, concrete class.
     */
    @Test
    void getSupportedModelClass_isPublicAndConcrete() {
        Class<?> result = handler.getSupportedModelClass();
        int modifiers = result.getModifiers();
        assertTrue(Modifier.isPublic(modifiers), "Returned class should be public");
        assertFalse(Modifier.isAbstract(modifiers), "Returned class should be concrete (not abstract)");
    }
}

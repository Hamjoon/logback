package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler
    mockContext;

    // instance under test
    SiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler before each test method.
        // The constructor that accepts a Context is assumed to exist.
        handler = new SiftModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – not strictly required but keeps the test tidy.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsSiftModelClass() {
        // GIVEN – the handler is already instantiated in @BeforeEach
        // WHEN
        Class<SiftModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(SiftModel.class, result, "getSupportedModelClass() must return SiftModel.class");
    }

    /**
     * Verify that {@code getSupportedModelClass()} returns the exact {@link SiftModel}
     * {@code Class} object.
     */
    @Test
    void testGetSupportedModelClass_ReturnsCorrectClass() {
        // WHEN
        Class<SiftModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(SiftModel.class, result, "getSupportedModelClass() must return SiftModel.class");
    }

    /**
     * Confirm that the {@code getSupportedModelClass} method is declared with
     * {@code protected} visibility.
     */
    @Test
    void testGetSupportedModelClass_MethodVisibility() throws NoSuchMethodException {
        // Use reflection to obtain the method declaration from the concrete class.
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Verify that the method is protected (and not public, private or package‑private).
        int modifiers = method.getModifiers();
        assertTrue(Modifier.isProtected(modifiers), "getSupportedModelClass() should be declared as protected");
        assertFalse(Modifier.isPublic(modifiers), "getSupportedModelClass() should not be public");
        assertFalse(Modifier.isPrivate(modifiers), "getSupportedModelClass() should not be private");
    }

    /**
     * Ensure that the {@code Class} returned by {@code getSupportedModelClass()}
     * is assignable to {@link Model}. This guarantees that {@code SiftModel}
     * correctly extends the framework's {@code Model} base class.
     */
    @Test
    void testGetSupportedModelClass_ReturnsAssignableToModel() {
        // WHEN
        Class<SiftModel> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(Model.class.isAssignableFrom(result), "The class returned by getSupportedModelClass() must be assignable to Model");
    }
}

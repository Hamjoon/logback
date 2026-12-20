package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context mockContext;

    private IfModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        // The constructor signature is assumed to accept a Context (as used in the original test framework).
        handler = new IfModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up after each test.
        handler = null;
    }

    @Test
    @DisplayName("getSupportedModelClass should return IfModel.class")
    void testGetSupportedModelClass() {
        // When
        Class<IfModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(IfModel.class, result, "The supported model class should be IfModel.class");
    }

    @Test
    @DisplayName("getSupportedModelClass should return IfModel.class")
    void testGetSupportedModelClass_returnsExactClass() {
        // When
        Class<IfModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(IfModel.class, result, "The supported model class should be IfModel.class");
    }

    @Test
    @DisplayName("getSupportedModelClass never returns null")
    void testGetSupportedModelClass_notNull() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotNull(result, "The returned Class object must not be null");
    }

    @Test
    @DisplayName("Returned Class instance is the same as IfModel.class (reference equality)")
    void testGetSupportedModelClass_referenceEquality() {
        Class<?> result = handler.getSupportedModelClass();
        assertSame(IfModel.class, result, "The returned Class should be the exact same instance as IfModel.class");
    }

    @Test
    @DisplayName("Fully‑qualified name of the returned Class matches the expected name")
    void testGetSupportedModelClass_fullyQualifiedName() {
        Class<?> result = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.conditional.IfModel", result.getName(), "The fully‑qualified name of the returned Class must match the expected IfModel name");
    }

    @Test
    @DisplayName("Returned Class is assignable from IfModel (isAssignableFrom check)")
    void testGetSupportedModelClass_assignableFromIfModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(result.isAssignableFrom(IfModel.class), "Returned Class should be assignable from IfModel (result.isAssignableFrom(IfModel.class) == true)");
    }

    @Test
    @DisplayName("IfModel is assignable from the returned Class (reverse assignability)")
    void testGetSupportedModelClass_ifModelAssignableFromReturned() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(IfModel.class.isAssignableFrom(result), "IfModel should be assignable from the returned Class (IfModel.class.isAssignableFrom(result) == true)");
    }

    @Test
    @DisplayName("Returned Class is not equal to an unrelated class such as Object.class")
    void testGetSupportedModelClass_notEqualToObjectClass() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotEquals(Object.class, result, "The returned Class must not be equal to Object.class");
    }

    @Test
    @DisplayName("Two consecutive calls return the identical Class object reference")
    void testGetSupportedModelClass_consistentInstance() {
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        assertSame(firstCall, secondCall, "Multiple invocations should return the same Class instance");
    }
}

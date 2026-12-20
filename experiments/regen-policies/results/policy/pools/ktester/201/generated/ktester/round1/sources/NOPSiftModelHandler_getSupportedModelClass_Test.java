package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // Mockito will create a mock Context
    mockContext;

    NOPSiftModelHandler handler;

    @Mock
    ModelInterpretationContext // Needed for makeInstance()
    mockMic;

    /**
     * Trivial subclass that does not override {@code getSupportedModelClass()}.
     */
    static class SubNOPSiftModelHandler extends NOPSiftModelHandler {

        SubNOPSiftModelHandler(Context ctx) {
            super(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor used in the original framework is assumed to exist.
        handler = new NOPSiftModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsSiftModelClass() {
        // GIVEN – the handler is already created in @BeforeEach
        // WHEN
        Class<SiftModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(SiftModel.class, result, "NOPSiftModelHandler should support SiftModel class");
    }

    @Test
    void getSupportedModelClass_isNonNull() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned Class object must never be null");
    }

    @Test
    void getSupportedModelClass_isDeterministic() {
        // WHEN – call the method twice
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        // THEN – both references must be identical (==)
        assertSame(first, second, "Successive invocations should return the same Class instance");
    }

    @Test
    void getSupportedModelClass_isAssignableToSiftModel() {
        Class<?> returned = handler.getSupportedModelClass();
        // The returned class must be assignable to SiftModel (it is SiftModel itself)
        assertTrue(SiftModel.class.isAssignableFrom(returned), "Returned class should be assignable to SiftModel");
    }

    @Test
    void getSupportedModelClass_isNotAssignableToModel() {
        Class<?> returned = handler.getSupportedModelClass();
        // The returned class should NOT be assignable to the generic Model class
        assertFalse(Model.class.isAssignableFrom(returned), "Returned class must not be assignable to the generic Model class");
    }

    @Test
    void getSupportedModelClass_identicalAcrossInstances() {
        // Create a second handler via the static factory method
        NOPSiftModelHandler secondHandler = NOPSiftModelHandler.makeInstance(mockContext, mockMic);
        Class<?> firstClass = handler.getSupportedModelClass();
        Class<?> secondClass = secondHandler.getSupportedModelClass();
        assertSame(firstClass, secondClass, "All NOPSiftModelHandler instances must return the same Class object");
    }

    @Test
    void getSupportedModelClass_identicalAcrossSubclassInstances() {
        SubNOPSiftModelHandler subHandler = new SubNOPSiftModelHandler(mockContext);
        Class<?> baseClass = handler.getSupportedModelClass();
        Class<?> subClass = subHandler.getSupportedModelClass();
        assertSame(baseClass, subClass, "Subclass instances should inherit the same Class reference");
    }

    @Test
    void getSupportedModelClass_reflectionVisibility_isProtected() throws NoSuchMethodException {
        Method method = NOPSiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        int mods = method.getModifiers();
        assertTrue(Modifier.isProtected(mods), "Method getSupportedModelClass should be protected");
    }

    @Test
    void getSupportedModelClass_reflectionAccessibility_isFalseByDefault() throws NoSuchMethodException {
        Method method = NOPSiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // By default a reflected Method is not accessible (i.e., accessible == false)
        assertFalse(method.canAccess(null), "Reflected Method should not be accessible without setAccessible(true)");
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void getSupportedModelClass_alwaysReturnsSiftModel(boolean dummy) {
        // The boolean parameter is unused; this simply shows that the same
        // assertion holds for any input scenario.
        assertEquals(SiftModel.class, handler.getSupportedModelClass(), "Regardless of external state, the method must return SiftModel.class");
    }
}

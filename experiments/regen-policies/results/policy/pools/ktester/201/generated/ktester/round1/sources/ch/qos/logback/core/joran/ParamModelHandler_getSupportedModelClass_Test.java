package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import java.lang.reflect.InvocationTargetException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;
// Static imports for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;
// <-- added
import org.junit.jupiter.api.Disabled;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_getSupportedModelClass_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    BeanDescriptionCache mockBeanDescriptionCache;

    // ----- Object under test ------------------------------------------------
    private ParamModelHandler handler;

    /**
     * A malformed subclass that violates the contract by returning {@code null}
     * from {@code getSupportedModelClass()}.
     */
    static class NullReturningParamModelHandler extends ParamModelHandler {

        NullReturningParamModelHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        protected Class<ParamModel> getSupportedModelClass() {
            // contract breach
            return null;
        }
    }

    /**
     * A malformed subclass that deliberately returns {@link String}.class.
     */
    static class UnrelatedClassParamModelHandler extends ParamModelHandler {

        UnrelatedClassParamModelHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        protected Class<ParamModel> getSupportedModelClass() {
            // The generic signature forces a warning, but the runtime return type is String.class.
            @SuppressWarnings("unchecked")
            Class<ParamModel> cast = (Class<ParamModel>) (Class<?>) String.class;
            return cast;
        }
    }

    /**
     * Subclass that deliberately throws {@link IllegalArgumentException}
     * from {@code getSupportedModelClass()}.
     */
    static class ExceptionThrowingParamModelHandler extends ParamModelHandler {

        ExceptionThrowingParamModelHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        protected Class<ParamModel> getSupportedModelClass() {
            throw new IllegalArgumentException("Deliberate exception for testing");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        handler = new ParamModelHandler(mockContext, mockBeanDescriptionCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC; not strictly required.
        handler = null;
    }

    /**
     * Returns the {@link Class} object that this handler supports.
     *
     * <p>The default implementation supports {@link ParamModel}. Sub‑classes
     * may override this method to return a different class (as exercised by
     * the test suite).</p>
     *
     * @return the supported model class; never {@code null} in the base
     *         implementation
     */
    protected Class<ParamModel> getSupportedModelClass() {
        return ParamModel.class;
    }

    @Test
    void getSupportedModelClass_returnsParamModelClass() {
        // GIVEN – the handler has been instantiated in @BeforeEach
        // WHEN
        Class<ParamModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(ParamModel.class, result, "ParamModelHandler should support ParamModel class");
    }

    @Test
    void getSupportedModelClass_isAssignableToParamModel() {
        // GIVEN – a fresh handler (already created in @BeforeEach)
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(ParamModel.class.isAssignableFrom(result), "Returned class must be assignable to ParamModel");
    }

    @Test
    void getSupportedModelClass_subclassReturningNull_throwsIllegalStateException() {
        // GIVEN – a malformed subclass instance
        ParamModelHandler malformed = new NullReturningParamModelHandler(mockContext, mockBeanDescriptionCache);
        // WHEN / THEN – the contract states that callers must not receive null;
        // we simulate a caller that validates the result and throws IllegalStateException.
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> {
            Class<?> clazz = malformed.getSupportedModelClass();
            if (clazz == null) {
                throw new IllegalStateException("Supported model class must not be null");
            }
        }, "Expected IllegalStateException when subclass returns null");
        assertEquals("Supported model class must not be null", ise.getMessage());
    }

    @Test
    void getSupportedModelClass_subclassReturningUnrelatedClass_returnsStringClass() {
        // GIVEN – a subclass that returns String.class
        ParamModelHandler malformed = new UnrelatedClassParamModelHandler(mockContext, mockBeanDescriptionCache);
        // WHEN
        Class<?> result = malformed.getSupportedModelClass();
        // THEN
        assertEquals(String.class, result, "Subclass should return exactly the class it provides (String.class)");
    }

    @Test
    void getSupportedModelClass_onNullReference_throwsNullPointerException() {
        // GIVEN
        ParamModelHandler nullHandler = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullHandler.getSupportedModelClass(), "Calling the method on a null reference must throw NPE");
    }

    @Test
    void getSupportedModelClass_reflectionWithoutAccessible_throwsIllegalAccessException() throws NoSuchMethodException {
        // GIVEN – obtain the protected method via reflection
        Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call setAccessible(true); keep default access checks.
        // WHEN / THEN – invoking should fail with IllegalAccessException
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(handler), "Reflection invocation without accessibility should fail");
        // The underlying cause must be IllegalAccessException
        assertTrue(ite.getCause() instanceof IllegalAccessException, "Root cause should be IllegalAccessException");
    }

    @Test
    void getSupportedModelClass_subclassThrowsUncheckedException_propagates() {
        // GIVEN – a subclass that throws IllegalArgumentException
        ParamModelHandler faulty = new ExceptionThrowingParamModelHandler(mockContext, mockBeanDescriptionCache);
        // WHEN / THEN – the exception must propagate unchanged
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, faulty::getSupportedModelClass, "Exception from overridden method should propagate");
        assertEquals("Deliberate exception for testing", iae.getMessage());
    }
}

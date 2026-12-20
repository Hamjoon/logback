package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler constructor
    mockContext;

    // instance under test
    IfModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context.
        handler = new IfModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsIfModelClass() {
        // GIVEN – the handler has been instantiated in @BeforeEach
        // WHEN
        Class<IfModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(IfModel.class, result, "getSupportedModelClass() should return the IfModel class object");
    }

    /**
     * Ensures that {@code getSupportedModelClass()} never returns {@code null},
     * even if the class loader behaves unexpectedly.
     */
    @Test
    void getSupportedModelClass_isNeverNull() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned Class object must not be null");
    }

    /**
     * Calls {@code getSupportedModelClass()} twice on the same handler instance
     * and verifies that the returned {@code Class} objects are the exact same
     * reference (identity consistency).
     */
    @Test
    void getSupportedModelClass_identityConsistency() {
        // WHEN
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // THEN
        assertSame(firstCall, secondCall, "Successive calls should return the identical Class reference");
    }

    /**
     * Verifies that the Class returned by {@code getSupportedModelClass()}
     * is assignable to {@link Model}, confirming it represents a valid model type.
     */
    @Test
    void getSupportedModelClass_isAssignableToModel() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(Model.class.isAssignableFrom(result), "Returned Class should be assignable to ch.qos.logback.core.model.Model");
    }

    /**
     * Uses reflection to check that the {@code getSupportedModelClass()} method
     * has {@code protected} visibility, as required by the {@code ModelHandlerBase}
     * contract.
     */
    @Test
    void getSupportedModelClass_hasProtectedVisibility() throws NoSuchMethodException {
        // GIVEN
        Method method = IfModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // THEN
        assertTrue(Modifier.isProtected(method.getModifiers()), "getSupportedModelClass() should be protected");
    }

    /**
     * Ensures that the generic return type of {@code getSupportedModelClass()}
     * is {@code Class<IfModel>}, i.e., the method signature preserves the specific
     * type parameter.
     */
    @Test
    void getSupportedModelClass_genericTypeSafety() throws NoSuchMethodException {
        // GIVEN
        Method method = IfModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        Type genericReturn = method.getGenericReturnType();
        // THEN
        assertTrue(genericReturn instanceof ParameterizedType, "The generic return type should be a ParameterizedType");
        ParameterizedType pType = (ParameterizedType) genericReturn;
        // Raw type must be Class
        assertEquals(Class.class, pType.getRawType(), "Raw type of the generic return should be java.lang.Class");
        // Actual type argument must be IfModel
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals(1, typeArgs.length, "Class should have exactly one type argument");
        assertEquals(IfModel.class, typeArgs[0], "The type argument of the returned Class should be IfModel");
    }
}

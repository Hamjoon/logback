package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // Mockito will provide a mock instance
    mockContext;

    SequenceNumberGeneratorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; the mock is sufficient for construction.
        handler = new SequenceNumberGeneratorModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references for GC; not strictly required but keeps the test tidy.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsSequenceNumberGeneratorModelClass() {
        // When
        Class<SequenceNumberGeneratorModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(SequenceNumberGeneratorModel.class, result, "getSupportedModelClass should return SequenceNumberGeneratorModel.class");
    }

    @Test
    void getSupportedModelClass_isAssignableToSequenceNumberGeneratorModel() {
        Class<?> returned = handler.getSupportedModelClass();
        // The returned class must be assignable to SequenceNumberGeneratorModel (exact match in this case)
        assertTrue(SequenceNumberGeneratorModel.class.isAssignableFrom(returned), "Returned class should be assignable to SequenceNumberGeneratorModel");
    }

    @Test
    void getSupportedModelClass_isNotAnotherModelClass() {
        Class<?> returned = handler.getSupportedModelClass();
        // Ensure it is not mistakenly another model class (using Model.class as a generic different type)
        assertNotEquals(Model.class, returned, "Returned class should not be the generic Model class");
    }

    @Test
    void getSupportedModelClass_reflectionDeclaredInHandler() throws Exception {
        // Obtain the method via reflection
        Method method = SequenceNumberGeneratorModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Invoke it on the handler instance
        Object result = method.invoke(handler);
        // Verify that the declaring class is SequenceNumberGeneratorModelHandler
        assertEquals(SequenceNumberGeneratorModelHandler.class, method.getDeclaringClass(), "Method should be declared in SequenceNumberGeneratorModelHandler");
        assertEquals(SequenceNumberGeneratorModel.class, result, "Reflected invocation should return SequenceNumberGeneratorModel.class");
    }

    @Test
    void getSupportedModelClass_multipleCallsReturnSameReference() {
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        // Reference equality check
        assertSame(first, second, "Multiple invocations should return the same Class instance");
    }

    @Test
    void getSupportedModelClass_genericReturnTypeIsParameterized() throws Exception {
        Method method = SequenceNumberGeneratorModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // The generic return type should be Class<SequenceNumberGeneratorModel>
        Type genericReturn = method.getGenericReturnType();
        assertTrue(genericReturn instanceof ParameterizedType, "Return type should be a ParameterizedType");
        ParameterizedType pType = (ParameterizedType) genericReturn;
        assertEquals(Class.class, pType.getRawType(), "Raw type of the generic return should be java.lang.Class");
        Type[] actualArgs = pType.getActualTypeArguments();
        assertEquals(1, actualArgs.length, "There should be exactly one actual type argument");
        assertEquals(SequenceNumberGeneratorModel.class, actualArgs[0], "Actual type argument should be SequenceNumberGeneratorModel");
    }

    @Test
    void getSupportedModelClass_hasProtectedNonStaticModifiers() throws Exception {
        Method method = SequenceNumberGeneratorModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        int mods = method.getModifiers();
        assertTrue(Modifier.isProtected(mods), "Method should be protected");
        assertFalse(Modifier.isStatic(mods), "Method should not be static");
        assertFalse(Modifier.isPublic(mods), "Method should not be public");
        assertFalse(Modifier.isPrivate(mods), "Method should not be private");
    }

    @Test
    void getSupportedModelClass_doesNotThrowException() {
        // Simple invocation – any exception would cause the test to fail
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Calling getSupportedModelClass should not throw any exception");
    }

    @Test
    void getSupportedModelClass_isAssignableToModelBase() {
        Class<?> returned = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(returned), "Returned class should be assignable to the generic Model base class");
    }

    @Test
    void getSupportedModelClass_isConcreteNonAbstractClass() {
        Class<?> returned = handler.getSupportedModelClass();
        assertFalse(returned.isInterface(), "Returned class should not be an interface");
        assertFalse(Modifier.isAbstract(returned.getModifiers()), "Returned class should be concrete (non‑abstract)");
    }

    @Test
    void getSupportedModelClass_hasExpectedPackageName() {
        Class<?> returned = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model", returned.getPackageName(), "Package name of the returned class should be ch.qos.logback.core.model");
    }
}

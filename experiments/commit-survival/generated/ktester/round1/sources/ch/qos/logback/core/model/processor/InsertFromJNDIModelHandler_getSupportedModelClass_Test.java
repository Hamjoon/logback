package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    InsertFromJNDIModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context is already created by @Mock
        handler = new InsertFromJNDIModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsInsertFromJNDIModelClass() throws Exception {
        // GIVEN – an instance of InsertFromJNDIModelHandler (already created in @BeforeEach)
        // WHEN – invoke the protected method via reflection
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> result = (Class<InsertFromJNDIModel>) method.invoke(handler);
        // THEN – the method should return InsertFromJNDIModel.class
        assertEquals(InsertFromJNDIModel.class, result, "getSupportedModelClass() should return InsertFromJNDIModel.class");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_basicAssertions() throws Exception {
        // GIVEN – an instance of InsertFromJNDIModelHandler (created in @BeforeEach)
        // WHEN – invoke the protected method via reflection
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> returnedClass = (Class<InsertFromJNDIModel>) method.invoke(handler);
        // THEN – verify the contract stipulated by the test cases
        assertNotNull(returnedClass, "The returned Class must not be null");
        assertEquals(InsertFromJNDIModel.class, returnedClass, "Should return the exact InsertFromJNDIModel class");
        assertTrue(InsertFromJNDIModel.class.isAssignableFrom(returnedClass), "Returned class must be assignable to InsertFromJNDIModel");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_subclass
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_subclassReturnsExactClass() throws Exception {
        // GIVEN – an anonymous subclass that does NOT override the method
        InsertFromJNDIModelHandler subclassHandler = new InsertFromJNDIModelHandler(mockContext) {
        };
        // WHEN – invoke the protected method via reflection on the subclass instance
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> returnedClass = (Class<InsertFromJNDIModel>) method.invoke(subclassHandler);
        // THEN – the result must still be the exact InsertFromJNDIModel class
        assertEquals(InsertFromJNDIModel.class, returnedClass, "Subclass should inherit the same supported model class");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_reflection
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_reflectionInvocation() throws Exception {
        // GIVEN – a fresh handler instance
        InsertFromJNDIModelHandler freshHandler = new InsertFromJNDIModelHandler(mockContext);
        // AND – the Method object obtained via reflection
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        // WHEN – invoke the method reflectively
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> returnedClass = (Class<InsertFromJNDIModel>) method.invoke(freshHandler);
        // THEN – the reflected call yields the same class object
        assertEquals(InsertFromJNDIModel.class, returnedClass, "Reflection should return InsertFromJNDIModel.class");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_concreteness
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_concretenessAndInterfaceChecks() throws Exception {
        // GIVEN – handler instance
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> returnedClass = (Class<InsertFromJNDIModel>) method.invoke(handler);
        // THEN – the returned class must be concrete and not an interface
        int modifiers = returnedClass.getModifiers();
        assertFalse(Modifier.isAbstract(modifiers), "Returned class must be concrete (non‑abstract)");
        assertFalse(returnedClass.isInterface(), "Returned class must not be an interface");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_classLoaderEquality
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_classLoaderEquality() throws Exception {
        // GIVEN – handler instance
        Method method = InsertFromJNDIModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> returnedClass = (Class<InsertFromJNDIModel>) method.invoke(handler);
        // THEN – the class loader of the returned class must be the same as that of InsertFromJNDIModel
        ClassLoader expectedLoader = InsertFromJNDIModel.class.getClassLoader();
        ClassLoader actualLoader = returnedClass.getClassLoader();
        assertSame(expectedLoader, actualLoader, "ClassLoader of the returned class should match that of InsertFromJNDIModel");
    }
}

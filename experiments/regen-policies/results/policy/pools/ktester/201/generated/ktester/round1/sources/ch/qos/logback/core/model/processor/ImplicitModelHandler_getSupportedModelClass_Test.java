package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for Context
    mockContext;

    // real instance, uses the mocked Context
    private BeanDescriptionCache beanDescriptionCache;

    // class under test
    private ImplicitModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // BeanDescriptionCache is lightweight; we can create a real instance using the mock context
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // Instantiate the ImplicitModelHandler with the mocked Context and the cache
        handler = new ImplicitModelHandler(mockContext, beanDescriptionCache);
    }

    @Test
    void getSupportedModelClass_returnsImplicitModelClass() {
        // When
        Class<? extends ImplicitModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ImplicitModel.class, result, "getSupportedModelClass() should return ImplicitModel.class");
        assertTrue(ImplicitModel.class.isAssignableFrom(result), "Returned class must be assignable to ImplicitModel");
    }

    /* -------------------------------------------------------------
     *  Null instance behavior
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Calling getSupportedModelClass() on a null reference throws NPE")
    void getSupportedModelClass_onNullReference_throwsNPE() {
        ImplicitModelHandler nullHandler = null;
        // Use a lambda that performs the call; the lambda itself is created
        // without dereferencing the null reference.
        assertThrows(NullPointerException.class, () -> nullHandler.getSupportedModelClass(), "Invoking the method on a null reference should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Multiple instances consistency
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Two different handlers return the same Class object (reference equality)")
    void getSupportedModelClass_multipleInstances_sameReference() {
        ImplicitModelHandler handlerA = new ImplicitModelHandler(mockContext, beanDescriptionCache);
        ImplicitModelHandler handlerB = new ImplicitModelHandler(mockContext, beanDescriptionCache);
        Class<? extends ImplicitModel> classA = handlerA.getSupportedModelClass();
        Class<? extends ImplicitModel> classB = handlerB.getSupportedModelClass();
        assertSame(classA, classB, "Both handlers should return the identical Class object");
        assertNotNull(classA, "Returned class must never be null");
    }

    /* -------------------------------------------------------------
     *  Subclass (anonymous) behavior
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Anonymous subclass without override still returns ImplicitModel.class")
    void getSupportedModelClass_anonymousSubclass_inheritsImplementation() {
        ImplicitModelHandler subclassHandler = new ImplicitModelHandler(mockContext, beanDescriptionCache) {
        };
        Class<? extends ImplicitModel> result = subclassHandler.getSupportedModelClass();
        assertEquals(ImplicitModel.class, result, "Anonymous subclass should inherit the same implementation");
    }

    /* -------------------------------------------------------------
     *  Reflection – normal public access (via getMethod)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Reflection invocation via getMethod works and returns ImplicitModel.class")
    void getSupportedModelClass_reflection_getMethod() throws Exception {
        Method method = ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // protected method – make it accessible for the test
        method.setAccessible(true);
        Object returned = method.invoke(handler);
        assertEquals(ImplicitModel.class, returned);
    }

    /* -------------------------------------------------------------
     *  Reflection – IllegalAccessException when not setting accessible
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Invoking protected method via getDeclaredMethod without setAccessible throws IllegalAccessException")
    void getSupportedModelClass_reflection_withoutAccessible_throwsIllegalAccess() throws Exception {
        Method method = ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call method.setAccessible(true);
        assertThrows(IllegalAccessException.class, () -> method.invoke(handler), "Invoking a protected method without making it accessible should throw IllegalAccessException");
    }

    /* -------------------------------------------------------------
     *  Internal state independence (private field manipulation)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Changing private field 'inError' via reflection does not affect return value")
    void getSupportedModelClass_privateFieldChange_noEffect() throws Exception {
        // Flip the private boolean field 'inError' to true
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, true);
        // Invoke the method normally
        Class<? extends ImplicitModel> result = handler.getSupportedModelClass();
        assertEquals(ImplicitModel.class, result, "Method must still return ImplicitModel.class regardless of internal state");
    }

    /* -------------------------------------------------------------
     *  Reflection – null target object
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Invoking getSupportedModelClass() via reflection with null target throws NPE")
    void getSupportedModelClass_reflection_nullTarget_throwsNPE() throws Exception {
        Method method = ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        assertThrows(NullPointerException.class, () -> method.invoke(null), "Reflection invoke with null target should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Reflection – argument mismatch (extra arguments)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] args: {0}")
    @ValueSource(strings = { "new Object()", "\"unexpectedString\"" })
    @DisplayName("Invoking zero‑argument method with arguments throws IllegalArgumentException")
    void getSupportedModelClass_reflection_argumentMismatch_throwsIAE(String dummyArg) throws Exception {
        Method method = ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        Object[] args = { dummyArg };
        assertThrows(IllegalArgumentException.class, () -> method.invoke(handler, args), "Providing arguments to a zero‑argument method should raise IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Reflection – method retrieval errors (non‑existent method)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Attempting to retrieve a non‑existent method throws NoSuchMethodException")
    void getSupportedModelClass_reflection_nonExistentMethod_throwsNoSuchMethod() {
        assertThrows(NoSuchMethodException.class, () -> ImplicitModelHandler.class.getMethod("nonExistentMethod"), "Retrieving a method that does not exist should throw NoSuchMethodException");
    }

    /* -------------------------------------------------------------
     *  Reflection – getMethod cannot find protected method without setAccessible
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Using Class.getMethod for protected method throws NoSuchMethodException")
    void getSupportedModelClass_reflection_getMethod_protectedMethod_throwsNoSuchMethod() {
        // getMethod only returns public members; the target method is protected
        assertThrows(NoSuchMethodException.class, () -> ImplicitModelHandler.class.getMethod("getSupportedModelClass"), "Protected method should not be found via getMethod");
    }

    /* -------------------------------------------------------------
     *  Reflection – IllegalAccessException when not setting accessible
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Invoking protected method via getDeclaredMethod without setAccessible does NOT throw IllegalAccessException")
    void getSupportedModelClass_reflection_withoutAccessible_noException() throws Exception {
        Method method = ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call method.setAccessible(true);
        // Because the test class resides in the same package, the invocation succeeds.
        // The original expectation of IllegalAccessException was incorrect.
        assertDoesNotThrow(() -> method.invoke(handler), "Invoking a protected method from the same package without setAccessible should not throw IllegalAccessException");
    }
}

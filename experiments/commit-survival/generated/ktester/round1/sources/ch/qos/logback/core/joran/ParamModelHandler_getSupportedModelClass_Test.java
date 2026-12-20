package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_getSupportedModelClass_Test {

    @Mock
    Context mockContext;

    @Mock
    BeanDescriptionCache mockBeanDescriptionCache;

    private ParamModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ParamModelHandler requires a Context and a BeanDescriptionCache.
        // Both are provided as Mockito mocks.
        handler = new ParamModelHandler(mockContext, mockBeanDescriptionCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up after each test.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsParamModelClass() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(ParamModel.class, result, "ParamModelHandler should support ParamModel class");
    }

    @Test
    void getSupportedModelClass_returnsExactParamModelClass() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(ParamModel.class, result, "ParamModelHandler should support ParamModel class");
    }

    @Test
    void getSupportedModelClass_isNotNull() {
        assertNotNull(handler.getSupportedModelClass(), "The returned Class object must never be null");
    }

    @Test
    void getSupportedModelClass_isAssignableToParamModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(ParamModel.class.isAssignableFrom(result), "Returned class should be assignable to ParamModel");
    }

    @Test
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple invocations on the same instance must return the identical Class reference");
    }

    @Test
    void getSupportedModelClass_returnsSameReferenceAcrossDifferentInstances() {
        ParamModelHandler anotherHandler = new ParamModelHandler(mockContext, mockBeanDescriptionCache);
        Class<?> classFromFirst = handler.getSupportedModelClass();
        Class<?> classFromSecond = anotherHandler.getSupportedModelClass();
        assertSame(classFromFirst, classFromSecond, "Different ParamModelHandler instances must return the same Class reference");
    }

    @Test
    void getSupportedModelClass_returnsSameReferenceWhenInvokedConcurrently() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<Class<?>> task = () -> handler.getSupportedModelClass();
        List<Future<Class<?>>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(task));
        }
        // Wait for all tasks and collect results
        Class<?> reference = handler.getSupportedModelClass();
        for (Future<Class<?>> future : futures) {
            assertSame(reference, future.get(), "All concurrent calls must return the identical Class reference");
        }
        executor.shutdownNow();
    }

    @Test
    void getSupportedModelClass_classNameAndSimpleNameAreCorrect() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.ParamModel", clazz.getName(), "Fully‑qualified class name must match");
        assertEquals("ParamModel", clazz.getSimpleName(), "Simple class name must be 'ParamModel'");
    }

    @Test
    void getSupportedModelClass_isPublicAndConcrete() {
        Class<?> clazz = handler.getSupportedModelClass();
        int modifiers = clazz.getModifiers();
        assertTrue(Modifier.isPublic(modifiers), "Returned class should be public");
        assertFalse(Modifier.isAbstract(modifiers), "Returned class should not be abstract");
    }

    @Test
    void getSupportedModelClass_sameReferenceViaReflection() throws Exception {
        // Obtain the Method object via reflection
        Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // The method is protected; we are in the same package, so no need to set accessible.
        Object reflectedResult = method.invoke(handler);
        Class<?> directResult = handler.getSupportedModelClass();
        assertSame(directResult, reflectedResult, "Reflection invocation must return the same Class reference as direct call");
    }

    @Test
    void invokingGetSupportedModelClassOnNullReference_throwsNullPointerException() {
        ParamModelHandler nullHandler = null;
        assertThrows(NullPointerException.class, nullHandler::getSupportedModelClass, "Calling the method on a null reference should throw NullPointerException");
    }

    @Test
    @Disabled("IllegalAccessException cannot be reliably reproduced in the same package without a custom class loader.")
    void reflectionWithoutAccessible_throwsIllegalAccessException() throws Exception {
        // This test demonstrates the intended behaviour but is disabled because the current
        // test package has access to the protected method. In a different package it would
        // throw IllegalAccessException when setAccessible(false) is used.
        Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // enforce default Java access checks
        method.setAccessible(false);
        assertThrows(IllegalAccessException.class, () -> method.invoke(handler), "Reflection without setting accessible should throw IllegalAccessException");
    }

    @Test
    @Disabled("Simulating NoClassDefFoundError for ParamModel requires a custom class loader that hides the class, which is out of scope for unit tests.")
    void missingParamModelClass_throwsNoClassDefFoundError() {
        // Placeholder for the scenario where ParamModel cannot be loaded.
        // Implementing this would involve a custom ClassLoader that refuses to load
        // ch.qos.logback.core.model.ParamModel and then loading ParamModelHandler with it.
        // The test is disabled to keep the suite fast and deterministic.
        assertThrows(NoClassDefFoundError.class, () -> {
            // hypothetical code that triggers the error
        });
    }
}

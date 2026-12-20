package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class AppenderModel_makeNewInstance_Test {

    @Test
    void testMakeNewInstanceCreatesNewAppenderModel() {
        // given
        AppenderModel original = new AppenderModel();
        // when
        AppenderModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(AppenderModel.class, newInstance, "makeNewInstance() should return an instance of AppenderModel");
        assertNotSame(original, newInstance, "makeNewInstance() should return a different object than the original");
    }

    /**
     * Ensure that two successive calls each produce a distinct object.
     */
    @Test
    void testMakeNewInstanceMultipleCallsReturnDistinctObjects() {
        // given
        AppenderModel original = new AppenderModel();
        // when
        AppenderModel firstInstance = original.makeNewInstance();
        AppenderModel secondInstance = original.makeNewInstance();
        // then
        assertNotNull(firstInstance);
        assertNotNull(secondInstance);
        assertNotSame(firstInstance, secondInstance, "Two calls to makeNewInstance() must not return the same reference");
    }

    /**
     * Confirm that the newly created instance does not inherit any state
     * from the caller (e.g., the 'name' property remains its default value).
     */
    @Test
    void testMakeNewInstanceStateIsolation() throws Exception {
        // given
        AppenderModel original = new AppenderModel();
        // Attempt to set a property on the original.  NamedComponentModel (the
        // superclass) defines a 'name' field; we use reflection to avoid compile‑time
        // coupling to its API.
        Field nameField = original.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(original, "originalName");
        // when
        AppenderModel newInstance = original.makeNewInstance();
        // then
        // The original's name should stay unchanged.
        assertEquals("originalName", nameField.get(original), "Original instance's name must remain unchanged after makeNewInstance()");
        // The new instance must have the default value (null) for the same field.
        assertNull(nameField.get(newInstance), "New instance should have default field values (name == null)");
    }

    /**
     * Invoke the protected makeNewInstance() via reflection and verify the result.
     */
    @Test
    void testMakeNewInstanceViaReflection() throws Exception {
        // given
        AppenderModel original = new AppenderModel();
        Method method = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        // when
        Object result = method.invoke(original);
        // then
        assertNotNull(result, "Reflection call should not return null");
        assertTrue(result instanceof AppenderModel, "Reflection call should return an AppenderModel instance");
        assertNotSame(original, result, "Reflection call should produce a different instance");
    }

    /**
     * Confirm that makeNewInstance() never throws an exception under normal conditions.
     */
    @Test
    void testMakeNewInstanceDoesNotThrow() {
        // given
        AppenderModel original = new AppenderModel();
        // when / then
        assertDoesNotThrow(() -> original.makeNewInstance(), "makeNewInstance() should complete without throwing any exception");
    }

    /**
     * Calling makeNewInstance() on a null reference must result in a NullPointerException.
     */
    @Test
    void testMakeNewInstanceOnNullReferenceThrowsNPE() {
        // given
        AppenderModel nullRef = null;
        // when / then
        assertThrows(NullPointerException.class, () -> {
            // The following line triggers the NPE before method execution.
            nullRef.makeNewInstance();
        }, "Invoking makeNewInstance() on a null reference should throw NullPointerException");
    }
}

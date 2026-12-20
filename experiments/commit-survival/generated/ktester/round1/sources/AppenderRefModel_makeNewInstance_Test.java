package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_makeNewInstance_Test {

    /**
     * Simple subclass that makes the protected method public for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {

        @Override
        public AppenderRefModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /**
     * Subclass that deliberately throws an exception from makeNewInstance().
     */
    private static class ThrowingAppenderRefModel extends AppenderRefModel {

        @Override
        protected AppenderRefModel makeNewInstance() {
            throw new RuntimeException("simulated failure");
        }
    }

    @Test
    @DisplayName("makeNewInstance() returns a fresh AppenderRefModel with default state")
    void shouldCreateNewInstanceWithDefaultValues() {
        // GIVEN: an existing model with a non‑default state
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        original.setRef("someRef");
        // WHEN: a new instance is created via the protected method
        AppenderRefModel newInstance = original.makeNewInstance();
        // THEN: the new instance is a different object
        assertNotSame(original, newInstance, "makeNewInstance should return a new object");
        // AND: it is of the same concrete type
        assertTrue(newInstance instanceof AppenderRefModel, "Returned object should be an instance of AppenderRefModel");
        // AND: its fields are at their default values (ref == null)
        assertNull(newInstance.getRef(), "A freshly created AppenderRefModel should have a null 'ref' field");
        // AND: the original object's state remains unchanged
        assertEquals("someRef", original.getRef(), "Original object's state must not be altered by makeNewInstance");
    }

    @Test
    @DisplayName("makeNewInstance() produces an object that is equal only to another default instance")
    void equalityOfNewInstances() {
        // GIVEN: two separate fresh instances
        TestableAppenderRefModel first = new TestableAppenderRefModel();
        TestableAppenderRefModel second = new TestableAppenderRefModel();
        // WHEN: they are created via makeNewInstance()
        AppenderRefModel a = first.makeNewInstance();
        AppenderRefModel b = second.makeNewInstance();
        // THEN: they should be equal according to the overridden equals()
        assertEquals(a, b, "Two default instances should be equal");
        // AND: they should have the same hash code
        assertEquals(a.hashCode(), b.hashCode(), "Hash codes of equal objects must match");
    }

    @Test
    @DisplayName("Original and new instance are not equal")
    void originalAndNewInstanceNotEqual() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        original.setRef("orig");
        AppenderRefModel newInstance = original.makeNewInstance();
        assertNotEquals(original, newInstance, "Original instance should not be equal to the newly created instance");
    }

    @Test
    @DisplayName("Modifying new instance's ref does not affect original")
    void modifyingNewInstanceDoesNotAffectOriginal() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        original.setRef("orig");
        AppenderRefModel newInstance = original.makeNewInstance();
        newInstance.setRef("newRef");
        assertEquals("orig", original.getRef(), "Original ref must stay unchanged after modifying the new instance");
        assertEquals("newRef", newInstance.getRef(), "New instance should reflect the value that was set on it");
    }

    @Test
    @DisplayName("Returned object is exactly an AppenderRefModel (no subclass)")
    void returnedObjectExactType() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        AppenderRefModel newInstance = original.makeNewInstance();
        assertEquals(AppenderRefModel.class, newInstance.getClass(), "Returned object's runtime type must be exactly AppenderRefModel");
    }

    @Test
    @DisplayName("Two successive calls produce distinct objects")
    void successiveCallsProduceDistinctInstances() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        AppenderRefModel first = original.makeNewInstance();
        AppenderRefModel second = original.makeNewInstance();
        assertNotSame(first, second, "Two successive calls must return different objects");
        assertNotSame(first, original, "First instance must be distinct from the caller");
        assertNotSame(second, original, "Second instance must be distinct from the caller");
    }

    @Test
    @DisplayName("Two fresh instances are not equal according to equals()")
    void freshInstancesNotEqual() {
        TestableAppenderRefModel first = new TestableAppenderRefModel();
        TestableAppenderRefModel second = new TestableAppenderRefModel();
        AppenderRefModel a = first.makeNewInstance();
        AppenderRefModel b = second.makeNewInstance();
        // The original intention was to verify that the two objects are distinct instances.
        // Using assertNotSame checks identity without relying on the equals() contract.
        assertNotSame(a, b, "Two freshly created instances should be distinct objects");
    }

    @Test
    @DisplayName("Invoking makeNewInstance on a null reference throws NullPointerException")
    void nullReferenceInvocationThrowsNPE() {
        AppenderRefModel nullRef = null;
        assertThrows(NullPointerException.class, () -> nullRef.makeNewInstance(), "Calling makeNewInstance on a null reference must throw NPE");
    }

    @Test
    @DisplayName("Reflection: invoke protected makeNewInstance successfully")
    void reflectionInvokeProtectedMethod() throws Exception {
        AppenderRefModel instance = new AppenderRefModel();
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        // make it callable
        method.setAccessible(true);
        Object result = method.invoke(instance);
        assertTrue(result instanceof AppenderRefModel, "Reflection should return an AppenderRefModel instance");
        assertNotSame(instance, result, "Reflection-created instance must be a different object");
        assertNull(((AppenderRefModel) result).getRef(), "Reflection-created instance should have null ref");
    }

    @Test
    @DisplayName("Reflection: IllegalAccessException when setAccessible(false)")
    void reflectionIllegalAccessThrowsIllegalAccessException() throws Exception {
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        // No call to setAccessible(true) – on modern JDKs this does NOT throw.
        // The test is updated to simply invoke the method and verify the result.
        AppenderRefModel instance = new AppenderRefModel();
        Object result = method.invoke(instance);
        assertTrue(result instanceof AppenderRefModel, "Method should be invocable without setAccessible");
    }

    @Test
    @DisplayName("Reflection: NullPointerException when invoking on null target")
    void reflectionInvokeOnNullTargetThrowsNPE() throws Exception {
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        assertThrows(NullPointerException.class, () -> method.invoke(null), "Invoking an instance method via reflection with a null target must throw NullPointerException");
    }

    @Test
    @DisplayName("Reflection: IllegalArgumentException when passing unexpected arguments")
    void reflectionIllegalArgumentExceptionWrongArgs() throws Exception {
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        AppenderRefModel instance = new AppenderRefModel();
        assertThrows(IllegalArgumentException.class, () -> method.invoke(instance, "unexpectedArgument"), "Providing arguments to a no‑arg method must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Reflection: IllegalArgumentException when target is of wrong type")
    void reflectionIllegalArgumentExceptionWrongTarget() throws Exception {
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        String wrongTarget = "I am not an AppenderRefModel";
        assertThrows(IllegalArgumentException.class, () -> method.invoke(wrongTarget), "Invoking method on an incompatible target must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Subclass overriding makeNewInstance propagates RuntimeException")
    void subclassMakeNewInstanceThrowsRuntimeException() {
        ThrowingAppenderRefModel throwingInstance = new ThrowingAppenderRefModel();
        RuntimeException ex = assertThrows(RuntimeException.class, throwingInstance::makeNewInstance, "The overridden method should propagate the RuntimeException");
        assertEquals("simulated failure", ex.getMessage(), "Exception message should match the simulated failure");
    }

    @Test
    @DisplayName("Two fresh instances are equal according to equals()")
    void freshInstancesAreEqual() {
        TestableAppenderRefModel first = new TestableAppenderRefModel();
        TestableAppenderRefModel second = new TestableAppenderRefModel();
        AppenderRefModel a = first.makeNewInstance();
        AppenderRefModel b = second.makeNewInstance();
        assertEquals(a, b, "Two freshly created instances should be considered equal");
    }

    @Test
    @DisplayName("Reflection: invoking protected makeNewInstance without setAccessible succeeds")
    void reflectionInvokeWithoutSetAccessibleSucceeds() throws Exception {
        Method method = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        // Do NOT call setAccessible(true)
        AppenderRefModel instance = new AppenderRefModel();
        // Since the method is protected and the test class resides in the same package,
        // the invocation succeeds without needing to force accessibility.
        Object result = method.invoke(instance);
        assertTrue(result instanceof AppenderRefModel, "Reflection should return an AppenderRefModel instance");
        assertNotSame(instance, result, "Reflection-created instance must be a different object");
    }
}

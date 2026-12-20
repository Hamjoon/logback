package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

class ComponentModel_makeNewInstance_Test {

    private TestableComponentModel original;

    /**
     * Simple subclass that makes the protected method accessible for testing.
     */
    private static class TestableComponentModel extends ComponentModel {

        /**
         * Exposes the protected {@code makeNewInstance()} as a public method.
         */
        @Override
        public ComponentModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        original = new TestableComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        original = null;
    }

    @Test
    void makeNewInstance_returnsNewComponentModelInstance() {
        // Given: an existing ComponentModel instance (original) – already set up in @BeforeEach
        // When: we invoke the method under test
        ComponentModel newInstance = original.makeNewInstance();
        // Then: a new, distinct instance of ComponentModel is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "Returned instance should be a different object");
        assertTrue(newInstance instanceof ComponentModel, "Returned instance should be of type ComponentModel");
        // The newly created instance should have default field values (className is null)
        assertNull(newInstance.getClassName(), "Newly created ComponentModel should have a null className by default");
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_basicProperties() {
        // Verify that a fresh instance is returned, distinct from the caller,
        // of the correct type and with default state (className == null).
        ComponentModel newInstance = original.makeNewInstance();
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "Returned instance should be a different object");
        assertTrue(newInstance instanceof ComponentModel, "Returned instance should be of type ComponentModel");
        assertNull(newInstance.getClassName(), "Newly created ComponentModel should have a null className by default");
        // Verify inheritance – the object must also be an instance of Model.
        assertTrue(newInstance instanceof Model, "Returned object should be an instance of Model (inheritance check)");
    }

    @Test
    void makeNewInstance_originalIndependence() {
        // Changing the original's state must not affect the newly created instance.
        original.setClassName("original");
        ComponentModel newInstance = original.makeNewInstance();
        // The new instance must still have a null className.
        assertNull(newInstance.getClassName(), "New instance must retain default className even after original is modified");
    }

    @Test
    void makeNewInstance_multipleCallsYieldDistinctObjects() {
        // Repeated invocations must produce distinct objects (no caching).
        ComponentModel first = original.makeNewInstance();
        ComponentModel second = original.makeNewInstance();
        assertNotSame(first, second, "Each call to makeNewInstance() should return a new object");
        // Both should have default state.
        assertNull(first.getClassName());
        assertNull(second.getClassName());
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance_reflection
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionInvocation() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // Access the protected method via reflection, make it accessible,
        // and verify that it executes without throwing IllegalAccessException.
        Method method = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        // suppress Java access checks
        method.setAccessible(true);
        ComponentModel reflectedInstance = (ComponentModel) method.invoke(original);
        assertNotNull(reflectedInstance, "Reflection should produce a non‑null instance");
        assertNotSame(original, reflectedInstance, "Reflected instance must be distinct");
        assertEquals(ComponentModel.class, reflectedInstance.getClass(), "Reflected instance must be of type ComponentModel");
        assertNull(reflectedInstance.getClassName(), "Reflected instance should have default className == null");
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance_subclass
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_subclassBehavior() {
        // Create an anonymous subclass that overrides toString().
        ComponentModel subclassInstance = new ComponentModel() {

            @Override
            public String toString() {
                return "OVERriddenToString";
            }
        };
        // The subclass does NOT override makeNewInstance(), so the call should
        // create a plain ComponentModel, not the anonymous subclass.
        ComponentModel created = subclassInstance.makeNewInstance();
        assertEquals(ComponentModel.class, created.getClass(), "makeNewInstance() must return a base ComponentModel, not the subclass type");
        assertNotEquals("OVERriddenToString", created.toString(), "toString() of the created object must NOT be the subclass's overridden version");
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance_hashCodeIndependence
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_hashCodeIndependence() {
        // Two fresh instances (className == null) are expected to have equal hashCodes,
        // but they must be distinct objects.
        ComponentModel a = original.makeNewInstance();
        ComponentModel b = original.makeNewInstance();
        assertNotSame(a, b, "Instances must be distinct references");
        assertEquals(a.hashCode(), b.hashCode(), "With identical state (className null) hashCodes are expected to be equal");
        // After mutating one instance's className, its hashCode should differ.
        a.setClassName("changed");
        assertNotEquals(a.hashCode(), b.hashCode(), "Changing className should affect hashCode, making it differ from the untouched instance");
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance_toStringNonNull
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_toStringNonNullAndContainsClassName() {
        ComponentModel instance = original.makeNewInstance();
        // Ensure toString() never returns null and does not throw.
        String description = assertDoesNotThrow(instance::toString, "toString() should not throw any exception");
        assertNotNull(description, "toString() must not return null");
        // The default implementation should contain the class name.
        assertTrue(description.contains("ComponentModel"), "toString() output should contain the word \"ComponentModel\"");
    }

    /* -------------------------------------------------------------
     * Group: makeNewInstance_noException
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_noExceptionThrown() {
        // The method should execute cleanly without propagating any exception.
        assertDoesNotThrow(() -> {
            ComponentModel result = original.makeNewInstance();
            // Additional sanity check – result should be usable.
            result.getClassName();
        }, "makeNewInstance() must not throw any exception");
    }
}

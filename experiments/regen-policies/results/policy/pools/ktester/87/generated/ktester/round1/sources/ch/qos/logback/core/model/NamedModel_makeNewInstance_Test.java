package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedModel_makeNewInstance_Test {

    /**
     * Exposes the protected {@code makeNewInstance()} method of {@link NamedModel}
     * so that it can be called from the test code.
     */
    private static class TestableNamedModel extends NamedModel {

        /**
         * Calls the protected method from the superclass.
         */
        public NamedModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    @DisplayName("makeNewInstance() should return a new, distinct NamedModel instance")
    void makeNewInstance_returnsNewInstance() {
        // given – a concrete NamedModel instance
        TestableNamedModel original = new TestableNamedModel();
        // when – invoking the protected method via the public wrapper
        NamedModel newInstance = original.callMakeNewInstance();
        // then – verify the contract
        assertNotNull(newInstance, "The created instance must not be null");
        assertNotSame(original, newInstance, "The created instance must be a different object");
        assertTrue(newInstance instanceof NamedModel, "The created instance must be of type NamedModel");
        // The default state of a freshly constructed NamedModel has a null name
        assertNull(newInstance.getName(), "The name of a newly created NamedModel should be null");
    }

    @Test
    @DisplayName("Returned instance implements Model and INamedModel")
    void makeNewInstance_implementsAllExpectedTypes() {
        TestableNamedModel original = new TestableNamedModel();
        NamedModel newInstance = original.callMakeNewInstance();
        assertTrue(newInstance instanceof Model, "Instance should implement Model");
        assertTrue(newInstance instanceof INamedModel, "Instance should implement INamedModel");
    }

    @Test
    @DisplayName("Modifying name on the returned instance does not affect the original")
    void makeNewInstance_modifyingReturnedDoesNotAffectOriginal() {
        TestableNamedModel original = new TestableNamedModel();
        original.setName("originalName");
        NamedModel returned = original.callMakeNewInstance();
        returned.setName("newName");
        // original must keep its original name
        assertEquals("originalName", original.getName(), "Changing the name on the returned instance must not change the original's name");
        // returned must have the new name
        assertEquals("newName", returned.getName(), "Returned instance should reflect the name we set on it");
    }

    @Test
    @DisplayName("Two consecutive calls produce two distinct objects")
    void makeNewInstance_twoCallsProduceDistinctObjects() {
        TestableNamedModel original = new TestableNamedModel();
        NamedModel first = original.callMakeNewInstance();
        NamedModel second = original.callMakeNewInstance();
        assertNotSame(first, second, "Each call must return a distinct object");
        assertNotNull(first);
        assertNotNull(second);
    }

    @Test
    @DisplayName("Returned instance has null name even if original's name was set")
    void makeNewInstance_nameIsNotCopiedFromOriginal() {
        TestableNamedModel original = new TestableNamedModel();
        original.setName("nonNullName");
        NamedModel returned = original.callMakeNewInstance();
        assertNull(returned.getName(), "The new instance must have a null name even when the original's name is non‑null");
    }

    @Test
    @DisplayName("Returned instance's concrete class is exactly NamedModel")
    void makeNewInstance_exactConcreteClass() {
        TestableNamedModel original = new TestableNamedModel();
        NamedModel returned = original.callMakeNewInstance();
        assertEquals(NamedModel.class, returned.getClass(), "The concrete class of the returned object must be NamedModel");
    }

    @Test
    @DisplayName("equals() returns false for original vs. newly created instance")
    void makeNewInstance_equalsIsFalse() {
        TestableNamedModel original = new TestableNamedModel();
        original.setName("someName");
        NamedModel returned = original.callMakeNewInstance();
        // The contract states that a freshly created instance should not be equal to the source.
        assertFalse(original.equals(returned), "Original instance should not be equal to the newly created instance");
        assertFalse(returned.equals(original), "Equality should be symmetric – newly created instance should not equal the original");
    }

    @Test
    @DisplayName("hashCode() differs between original and newly created instance")
    void makeNewInstance_hashCodeDiffers() {
        TestableNamedModel original = new TestableNamedModel();
        original.setName("hashTest");
        NamedModel returned = original.callMakeNewInstance();
        // In most implementations hashCode depends on internal state; with different state it should differ.
        assertNotEquals(original.hashCode(), returned.hashCode(), "Hash codes of distinct instances should not be equal");
    }

    @Test
    @DisplayName("Class loader of returned instance matches that of the original")
    void makeNewInstance_sameClassLoader() {
        TestableNamedModel original = new TestableNamedModel();
        NamedModel returned = original.callMakeNewInstance();
        ClassLoader originalLoader = NamedModel.class.getClassLoader();
        ClassLoader returnedLoader = returned.getClass().getClassLoader();
        assertSame(originalLoader, returnedLoader, "The class loader of the new instance must be the same as that of NamedModel");
    }
}

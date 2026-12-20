package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_makeNewInstance_Test {

    @Test
    void makeNewInstanceCreatesDistinctObject() {
        // given
        SerializeModelModel original = new SerializeModelModel();
        // when
        SerializeModelModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a new object, not the same instance");
        assertEquals(SerializeModelModel.class, newInstance.getClass(), "The returned object should be of type SerializeModelModel");
        // The default state of a newly created SerializeModelModel should have a null file
        assertNull(newInstance.getFile(), "New instance should have a null file by default");
    }

    /**
     * Ensure that mutable state (the {@code file} property) is **not** copied to the new instance.
     */
    @Test
    void makeNewInstanceDoesNotCopyFileField() {
        // given
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("config.xml");
        // when
        SerializeModelModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getFile(), "The file field of the newly created instance must remain null even after the original is mutated");
    }

    /**
     * The original (with a non‑null {@code file}) and the freshly created instance must not be equal.
     */
    @Test
    void makeNewInstanceNotEqualToOriginalWhenStateDiffers() {
        // given
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("config.xml");
        // when
        SerializeModelModel newInstance = original.makeNewInstance();
        // then
        assertNotEquals(original, newInstance, "Objects with different internal state (file set vs. null) should not be equal");
    }

    /**
     * Changing the state of the original should affect its {@code hashCode},
     * while the new instance retains the default hash code, confirming independence.
     */
    @Test
    void hashCodeDiffersAfterStateChange() {
        // given
        SerializeModelModel original = new SerializeModelModel();
        int hashBefore = original.hashCode();
        // mutate original
        original.setFile("config.xml");
        int hashAfter = original.hashCode();
        // when
        SerializeModelModel newInstance = original.makeNewInstance();
        int newInstanceHash = newInstance.hashCode();
        // then
        assertNotEquals(hashBefore, hashAfter, "hashCode of the original should change after its mutable state changes");
        assertNotEquals(hashAfter, newInstanceHash, "hashCode of the new instance should differ from the mutated original");
    }

    /**
     * Confirm that the factory method respects the concrete return type.
     */
    @Test
    void makeNewInstanceIsInstanceOfSerializeModelModel() {
        // given
        SerializeModelModel original = new SerializeModelModel();
        // when
        SerializeModelModel newInstance = original.makeNewInstance();
        // then
        assertTrue(newInstance instanceof SerializeModelModel, "Returned object must be an instance of SerializeModelModel");
    }
}

package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.HashSet;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewSequenceNumberGeneratorModel() {
        // given
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertTrue(newInstance instanceof SequenceNumberGeneratorModel, "Returned object should be an instance of SequenceNumberGeneratorModel");
        assertNotSame(original, newInstance, "makeNewInstance() should return a new object, not the original instance");
    }

    /**
     * Two consecutive calls on the same source instance must yield distinct objects.
     */
    @Test
    void makeNewInstance_multipleCallsOnSameSourceYieldDistinctObjects() {
        // given
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel first = source.makeNewInstance();
        SequenceNumberGeneratorModel second = source.makeNewInstance();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two calls on the same source should produce different instances");
    }

    /**
     * The created instance must be assignable to the superclass {@link ComponentModel}.
     */
    @Test
    void makeNewInstance_isAssignableToComponentModel() {
        // given
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel created = source.makeNewInstance();
        // then
        assertTrue(created instanceof ComponentModel, "The instance returned by makeNewInstance should be assignable to ComponentModel");
    }

    /**
     * No exception should be thrown and a non‑null instance must be returned.
     */
    @Test
    void makeNewInstance_noExceptionAndNotNull() {
        // given
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        // when / then
        assertDoesNotThrow(() -> {
            SequenceNumberGeneratorModel created = source.makeNewInstance();
            assertNotNull(created, "Result should not be null");
        });
    }

    /**
     * The class loader of the newly created instance must be identical to that of the caller.
     */
    @Test
    void makeNewInstance_classLoaderIsIdentical() {
        // given
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel created = source.makeNewInstance();
        // then
        ClassLoader sourceLoader = source.getClass().getClassLoader();
        ClassLoader createdLoader = created.getClass().getClassLoader();
        assertSame(sourceLoader, createdLoader, "Class loader of the new instance should be the same as the caller's class loader");
    }

    /**
     * Calls on different source instances must not share references.
     * Four objects (two per source) are created and verified to be distinct.
     */
    @Test
    void makeNewInstance_differentSourcesYieldDistinctObjects() {
        // given
        SequenceNumberGeneratorModel sourceA = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel sourceB = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel a1 = sourceA.makeNewInstance();
        SequenceNumberGeneratorModel a2 = sourceA.makeNewInstance();
        SequenceNumberGeneratorModel b1 = sourceB.makeNewInstance();
        SequenceNumberGeneratorModel b2 = sourceB.makeNewInstance();
        // then
        Set<SequenceNumberGeneratorModel> set = new HashSet<>();
        set.add(a1);
        set.add(a2);
        set.add(b1);
        set.add(b2);
        assertEquals(4, set.size(), "All four created instances should be distinct (no shared references)");
    }

    /**
     * Chaining makeNewInstance calls must always produce a fresh object.
     */
    @Test
    void makeNewInstance_chainingProducesNewDistinctInstances() {
        // given
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        // when
        SequenceNumberGeneratorModel first = original.makeNewInstance();
        SequenceNumberGeneratorModel second = first.makeNewInstance();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(original, first, "First instance must differ from original");
        assertNotSame(first, second, "Second instance must differ from first");
        assertNotSame(original, second, "Second instance must also differ from original");
    }

    /**
     * The class exposes a public no‑argument constructor that can be invoked via reflection.
     */
    @Test
    void makeNewInstance_reflectionPublicNoArgConstructor() throws Exception {
        // when
        Constructor<SequenceNumberGeneratorModel> ctor = SequenceNumberGeneratorModel.class.getDeclaredConstructor();
        // Ensure the constructor is accessible (it is public, but we call setAccessible for safety)
        ctor.setAccessible(true);
        SequenceNumberGeneratorModel reflectedInstance = ctor.newInstance();
        // then
        assertNotNull(reflectedInstance, "Reflection should produce a non‑null instance");
        assertTrue(reflectedInstance instanceof SequenceNumberGeneratorModel, "Reflected instance should be of type SequenceNumberGeneratorModel");
    }
}

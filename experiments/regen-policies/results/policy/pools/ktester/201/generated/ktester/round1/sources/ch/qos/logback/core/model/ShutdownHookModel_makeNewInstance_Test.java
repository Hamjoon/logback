package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewShutdownHookModelInstance() {
        // given
        ShutdownHookModel original = new ShutdownHookModel();
        // when
        ShutdownHookModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ShutdownHookModel.class, newInstance, "Returned object should be an instance of ShutdownHookModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object from the original");
    }

    /**
     * Verify that {@code makeNewInstance()} returns a non‑null object of the
     * exact type {@link ShutdownHookModel}.
     */
    @Test
    void makeNewInstance_returnsNonNullExactType() {
        // given
        ShutdownHookModel original = new ShutdownHookModel();
        // when
        ShutdownHookModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ShutdownHookModel.class, newInstance, "Returned object should be an instance of ShutdownHookModel");
    }

    /**
     * Because {@code ShutdownHookModel} extends {@link ComponentModel},
     * the created instance must also be assignable to {@code ComponentModel}.
     */
    @Test
    void makeNewInstance_isAssignableToComponentModel() {
        // given
        ShutdownHookModel original = new ShutdownHookModel();
        // when
        ShutdownHookModel newInstance = original.makeNewInstance();
        // then
        assertTrue(newInstance instanceof ComponentModel, "Returned instance should be assignable to ComponentModel");
    }

    /**
     * Two successive calls must produce distinct objects (no caching or singleton).
     */
    @Test
    void makeNewInstance_twoCallsProduceDistinctInstances() {
        // given
        ShutdownHookModel original = new ShutdownHookModel();
        // when
        ShutdownHookModel first = original.makeNewInstance();
        ShutdownHookModel second = original.makeNewInstance();
        // then
        assertNotSame(first, second, "Each invocation should return a fresh instance, not the same reference");
    }

    /**
     * The method should execute without throwing any exception under normal
     * circumstances.
     */
    @Test
    void makeNewInstance_doesNotThrowException() {
        // given
        ShutdownHookModel original = new ShutdownHookModel();
        // when / then
        assertDoesNotThrow(() -> original.makeNewInstance(), "makeNewInstance() should not throw any exception");
    }
}

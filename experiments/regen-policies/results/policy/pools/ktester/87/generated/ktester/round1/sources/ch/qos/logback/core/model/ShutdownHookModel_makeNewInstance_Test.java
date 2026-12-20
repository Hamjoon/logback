package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsANewShutdownHookModelInstance() {
        // given: an existing ShutdownHookModel instance
        ShutdownHookModel original = new ShutdownHookModel();
        // when: invoking the protected makeNewInstance() method
        ShutdownHookModel newInstance = original.makeNewInstance();
        // then: a non‑null, distinct instance of the same type is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "makeNewInstance() should return a different instance");
        assertTrue(newInstance instanceof ShutdownHookModel, "Returned object should be an instance of ShutdownHookModel");
    }

    /**
     * Verify that two successive calls to {@code makeNewInstance()} on the same
     * object produce two distinct instances.
     */
    @Test
    void makeNewInstance_multipleCalls_returnDistinctInstances() {
        // given: an existing ShutdownHookModel instance
        ShutdownHookModel original = new ShutdownHookModel();
        // when: invoking makeNewInstance() twice
        ShutdownHookModel firstInstance = original.makeNewInstance();
        ShutdownHookModel secondInstance = original.makeNewInstance();
        // then: both instances are non‑null and not the same reference
        assertNotNull(firstInstance, "First call should not return null");
        assertNotNull(secondInstance, "Second call should not return null");
        assertNotSame(firstInstance, secondInstance, "Two successive calls should return distinct objects");
        assertTrue(firstInstance instanceof ShutdownHookModel, "First instance should be of type ShutdownHookModel");
        assertTrue(secondInstance instanceof ShutdownHookModel, "Second instance should be of type ShutdownHookModel");
    }
}

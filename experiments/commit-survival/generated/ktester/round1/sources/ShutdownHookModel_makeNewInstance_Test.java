package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ShutdownHookModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewShutdownHookModel() {
        // given: an existing instance of ShutdownHookModel
        ShutdownHookModel original = new ShutdownHookModel();
        // when: invoking the protected makeNewInstance method
        ShutdownHookModel newInstance = original.makeNewInstance();
        // then: a non‑null, distinct instance of the same type is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ShutdownHookModel.class, newInstance, "Returned object should be an instance of ShutdownHookModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object from the original");
    }

    /**
     * Test case: the method should return a non‑null instance of {@link ShutdownHookModel}.
     */
    @Test
    @DisplayName("makeNewInstance() returns a non‑null ShutdownHookModel")
    void makeNewInstance_returnsNonNullInstance() {
        // given: an existing instance (required to access the protected method)
        ShutdownHookModel original = new ShutdownHookModel();
        // when: invoking the protected method
        ShutdownHookModel result = original.makeNewInstance();
        // then: result must be non‑null and of the correct type
        assertNotNull(result, "makeNewInstance() should not return null");
        assertInstanceOf(ShutdownHookModel.class, result, "Returned object should be an instance of ShutdownHookModel");
    }

    /**
     * Test case: two successive calls must yield two distinct objects.
     */
    @Test
    @DisplayName("makeNewInstance() returns distinct instances on successive calls")
    void makeNewInstance_returnsDistinctInstancesOnSuccessiveCalls() {
        // given: an original model to call the protected method on
        ShutdownHookModel original = new ShutdownHookModel();
        // when: invoking the method twice
        ShutdownHookModel firstInstance = original.makeNewInstance();
        ShutdownHookModel secondInstance = original.makeNewInstance();
        // then: both instances are non‑null, of the correct type, and not the same reference
        assertNotNull(firstInstance, "First call should not return null");
        assertNotNull(secondInstance, "Second call should not return null");
        assertInstanceOf(ShutdownHookModel.class, firstInstance, "First result should be a ShutdownHookModel");
        assertInstanceOf(ShutdownHookModel.class, secondInstance, "Second result should be a ShutdownHookModel");
        assertNotSame(firstInstance, secondInstance, "Two successive calls must produce distinct instances");
    }
}

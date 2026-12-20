package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ShutdownHookModel#makeNewInstance()}.
 *
 * The method is {@code protected}, but because this test resides in the same
 * package it can be accessed directly. The test verifies that a non‑null
 * instance is returned, that the returned instance is of the same concrete
 * type as the caller, and that it is a distinct object (i.e. not the same
 * reference as the original instance).
 */
public class ShutdownHookModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of ShutdownHookModel.
        // If ShutdownHookModel is abstract, this anonymous subclass will make it concrete.
        ShutdownHookModel original = new ShutdownHookModel() {
            // No additional behaviour needed for the test.
        };

        // Act: invoke the protected method. Because the test class is in the same
        // package, the protected visibility allows direct access.
        ShutdownHookModel newInstance = original.makeNewInstance();

        // Assert: the new instance should not be null.
        assertNotNull("makeNewInstance() returned null", newInstance);

        // Assert: the new instance should be a different object.
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);

        // Assert: the concrete class of the new instance should be the same as the original's class.
        assertEquals("The new instance should be of the same concrete type",
                original.getClass(), newInstance.getClass());

        // Additional sanity check using Hamcrest (optional but demonstrates usage).
        assertThat(newInstance, Matchers.instanceOf(original.getClass()));
    }
}

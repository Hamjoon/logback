package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link StatusListenerModel#makeNewInstance()}.
 */
public class StatusListenerModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class ExposedStatusListenerModel extends StatusListenerModel {
        public StatusListenerModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the exposing subclass
        ExposedStatusListenerModel original = new ExposedStatusListenerModel();

        // Act: invoke the protected method via the public wrapper
        StatusListenerModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned instance should be a fresh object, not the same as the caller
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        // Assert: the returned instance should be exactly of type StatusListenerModel
        assertEquals("Returned instance should be of type StatusListenerModel",
                StatusListenerModel.class, newInstance.getClass());
    }
}

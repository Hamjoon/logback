package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link StatusListenerModel#makeNewInstance()}.
 */
public class StatusListenerModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance} method.
     */
    private static class TestableStatusListenerModel extends StatusListenerModel {
        public StatusListenerModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a testable instance
        TestableStatusListenerModel original = new TestableStatusListenerModel();

        // Act: invoke the protected method via the subclass helper
        StatusListenerModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance of the exact class is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertThat("Returned object should be an instance of StatusListenerModel",
                newInstance, Matchers.instanceOf(StatusListenerModel.class));
        assertEquals("Returned object's class should be exactly StatusListenerModel",
                StatusListenerModel.class, newInstance.getClass());
        assertNotSame("Returned instance should be a different object than the caller",
                original, newInstance);
    }
}

package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusListenerModel#makeNewInstance()}.
 */
public class StatusListenerModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model instance (protected method is visible because we are in the same package)
        StatusListenerModel model = new StatusListenerModel();

        // Act: invoke the protected factory method
        Object newInstance = model.makeNewInstance();

        // Assert: a non‑null object is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the returned object is of the expected concrete type
        assertThat("Returned instance should be an OnConsoleStatusListener",
                newInstance, Matchers.instanceOf(OnConsoleStatusListener.class));

        // Assert: each call returns a distinct object (i.e., a new instance each time)
        Object secondInstance = model.makeNewInstance();
        assertNotSame("Each call to makeNewInstance() should produce a new object",
                newInstance, secondInstance);
    }
}

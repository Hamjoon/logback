package ch.qos.logback.core.model;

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
        // Arrange: create a model instance and tell it which concrete class to instantiate
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(OnConsoleStatusListener.class.getName());

        // Act: invoke the protected factory method
        Object firstInstance = model.makeNewInstance();

        // Assert: a non‑null object is returned
        assertNotNull("makeNewInstance() should not return null", firstInstance);

        // Assert: the returned object is of the expected concrete type
        assertThat("Returned instance should be an OnConsoleStatusListener",
                firstInstance, Matchers.instanceOf(OnConsoleStatusListener.class));

        // Assert: each call returns a distinct object (i.e., a new instance each time)
        Object secondInstance = model.makeNewInstance();
        assertNotSame("Each call to makeNewInstance() should produce a new object",
                firstInstance, secondInstance);
    }
}

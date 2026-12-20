package ch.qos.logback.core.model;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link StatusListenerModel#makeNewInstance()}.
 */
public class StatusListenerModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model and tell it which concrete StatusListener class to instantiate.
        StatusListenerModel model = new StatusListenerModel();
        // The correct setter name in StatusListenerModel is setClass (not setClazz).
        model.setClass(OnConsoleStatusListener.class.getName());

        // Act: invoke the protected method (accessible because we are in the same package).
        Object instance = model.makeNewInstance();

        // Assert: a non‑null instance of the expected type is returned.
        assertNotNull("makeNewInstance should not return null", instance);
        assertTrue("Instance should implement StatusListener", instance instanceof StatusListener);
        assertThat(instance, Matchers.instanceOf(OnConsoleStatusListener.class));
    }
}

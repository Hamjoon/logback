package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SDTest {

    @Test
    public void testReset() {
        // Arrange: create a manager and register two mock LifeCycle components.
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle lc1 = Mockito.mock(LifeCycle.class);
        LifeCycle lc2 = Mockito.mock(LifeCycle.class);

        manager.add(lc1);
        manager.add(lc2);

        // Act: invoke reset().
        manager.reset();

        // Assert: each component must have been stopped.
        Mockito.verify(lc1).stop();
        Mockito.verify(lc2).stop();

        // Assert: the internal component collection must be empty after reset.
        try {
            Field componentsField = LifeCycleManager.class.getDeclaredField("components");
            componentsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
            assertTrue("Components list should be empty after reset", components.isEmpty());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal structure changes, fail the test with a clear message.
            fail("Unable to access LifeCycleManager components field: " + e.getMessage());
        }
    }
}

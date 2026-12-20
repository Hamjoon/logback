package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 *
 * The original test used {@code manager.add(...)} which is not present in the
 * current {@code LifeCycleManager} API.  To keep the test focused on the
 * {@code reset()} behaviour we inject mock {@link LifeCycle} instances
 * directly into the private {@code components} field via reflection.
 */
public class LifeCycleManager_reset_2_SDTest {

    @Test
    public void testReset() {
        // Arrange: create a manager and inject two mock LifeCycle components.
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle lc1 = Mockito.mock(LifeCycle.class);
        LifeCycle lc2 = Mockito.mock(LifeCycle.class);

        // Use reflection to populate the private 'components' list.
        try {
            Field componentsField = LifeCycleManager.class.getDeclaredField("components");
            componentsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
            if (components == null) {
                // If the field is null (unlikely), create a new list and set it.
                components = new ArrayList<>();
                componentsField.set(manager, components);
            }
            components.add(lc1);
            components.add(lc2);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access or initialise LifeCycleManager components field: " + e.getMessage());
        }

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
            fail("Unable to access LifeCycleManager components field after reset: " + e.getMessage());
        }
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 */
public class LifeCycleManager_register_1_SBTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Use reflection to obtain the private "components" collection
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);

        // Pre‑condition: the collection should be empty
        assertTrue("components collection should be empty before registration", components.isEmpty());

        // Act: register the component
        manager.register(component);

        // Assert: the collection now contains exactly the registered component
        assertEquals("components collection should contain one element after registration", 1, components.size());
        assertTrue("registered component should be present in the collection", components.contains(component));
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Iterator;

import static org.junit.Assert.*;

public class LifeCycleManager_register_1_SBDTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        manager.register(component);

        // Assert: the internal components collection contains the registered component
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);

        assertEquals("components collection should contain exactly one element after registration",
                1, components.size());

        // Verify that the stored element is the same instance we registered
        Iterator<LifeCycle> iterator = components.iterator();
        assertTrue("components collection should not be empty", iterator.hasNext());
        LifeCycle stored = iterator.next();
        assertSame("the registered component should be the same instance as the mock", component, stored);
    }
}

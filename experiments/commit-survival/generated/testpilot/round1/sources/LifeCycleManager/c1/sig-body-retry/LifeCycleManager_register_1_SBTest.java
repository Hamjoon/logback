package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class LifeCycleManager_register_1_SBTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Act: register the mock component
        manager.register(mockComponent);

        // Assert: the internal 'components' collection should contain the mock component
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);

        assertNotNull("components collection should not be null", components);
        assertEquals("components collection should contain exactly one element after registration", 1, components.size());
        assertTrue("registered component should be present in the collection", components.contains(mockComponent));
    }
}

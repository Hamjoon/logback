package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Act: register the mock component
        manager.register(mockComponent);

        // Assert: the internal collection now contains the mock component
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        Object raw = componentsField.get(manager);
        assertTrue("components field should be a Collection", raw instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) raw;

        assertThat("registered component should be present", components, Matchers.hasItem(mockComponent));
    }
}

package ch.qos.logback.core;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SDTest {

    @Test
    public void testReset() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a manager and two mock LifeCycle components
        // -----------------------------------------------------------------
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle comp1 = Mockito.mock(LifeCycle.class);
        LifeCycle comp2 = Mockito.mock(LifeCycle.class);

        // Register the components with the manager via reflection (the public add method is not available)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);
        components.add(comp1);
        components.add(comp2);

        // Verify that the manager really holds the two components
        assertThat(components, hasSize(2));

        // -----------------------------------------------------------------
        // Act – invoke reset()
        // -----------------------------------------------------------------
        manager.reset();

        // -----------------------------------------------------------------
        // Assert – each component must have been stopped exactly once
        // -----------------------------------------------------------------
        Mockito.verify(comp1, Mockito.times(1)).stop();
        Mockito.verify(comp2, Mockito.times(1)).stop();

        // -----------------------------------------------------------------
        // Assert – the manager must no longer contain any components
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> afterReset = (Collection<LifeCycle>) componentsField.get(manager);
        assertThat(afterReset, is(empty()));
    }
}

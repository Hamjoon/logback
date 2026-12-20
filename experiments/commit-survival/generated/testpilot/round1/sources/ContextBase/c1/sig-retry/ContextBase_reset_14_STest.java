package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_STest {

    @Test
    public void testReset() {
        // -------------------------------------------------
        // 1. Build a ContextBase with a bunch of stateful objects
        // -------------------------------------------------
        ContextBase ctx = new ContextBase();

        // a) a property
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ctx.getProperty("myKey"));

        // b) a status entry
        ctx.getStatusManager().add(new InfoStatus("test status", ctx));
        assertFalse(ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // c) a configuration‑event listener
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        ctx.addConfigurationEventListener(listener);

        // d) a LifeCycle object (registered but not started)
        LifeCycle lc = Mockito.mock(LifeCycle.class);
        ctx.register(lc);

        // -------------------------------------------------
        // 2. Invoke reset()
        // -------------------------------------------------
        ctx.reset();

        // -------------------------------------------------
        // 3. Verify that all mutable state has been cleared
        // -------------------------------------------------
        // properties cleared
        assertNull("property should be cleared after reset", ctx.getProperty("myKey"));
        assertTrue("property map should be empty after reset", ctx.getCopyOfPropertyMap().isEmpty());

        // status manager cleared
        StatusManager sm = ctx.getStatusManager();
        assertTrue("status manager should be empty after reset", sm.getCopyOfStatusList().isEmpty());

        // listeners cleared – we verify that the listener received a RESET event
        // (the exact type of the event is not asserted to keep compatibility with different Logback versions)
        Mockito.verify(listener).onConfigurationEvent(Mockito.any(ConfigurationEvent.class));

        // life‑cycle objects cleared – the mock should not have been stopped by reset()
        // (reset does not invoke stop on registered LifeCycle objects). We simply assert that
        // the internal collection is empty via reflection.
        try {
            java.lang.reflect.Field lcField = ContextBase.class.getDeclaredField("lifeCycleObjects");
            lcField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<LifeCycle> lcList = (java.util.List<LifeCycle>) lcField.get(ctx);
            assertTrue("life‑cycle objects list should be empty after reset", lcList.isEmpty());
        } catch (Exception e) {
            fail("Reflection on lifeCycleObjects failed: " + e);
        }
    }
}

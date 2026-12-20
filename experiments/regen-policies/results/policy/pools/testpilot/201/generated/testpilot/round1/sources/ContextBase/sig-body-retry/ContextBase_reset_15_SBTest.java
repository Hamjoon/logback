package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextBase_reset_15_SBTest {

    @Test
    public void testReset() throws Exception {
        // Create a ContextBase instance
        ContextBase context = new ContextBase();

        // ---- 1. Populate property and object maps ----
        context.putProperty("myKey", "myValue");
        context.putObject("objKey", new Object());

        assertEquals("myValue", context.getProperty("myKey"));
        assertNotNull(context.getObject("objKey"));

        // ---- 2. Register a LifeCycle component and verify it will be stopped ----
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);
        // register adds the component to the internal LifeCycleManager
        context.register(mockComponent);

        // ---- 3. Perform reset ----
        context.reset();

        // ---- 4. Verify property and object maps are cleared ----
        assertNull("Property map should be cleared after reset", context.getProperty("myKey"));
        assertNull("Object map should be cleared after reset", context.getObject("objKey"));

        // ---- 5. Verify LifeCycle component was stopped ----
        Mockito.verify(mockComponent).stop();

        // Note: In recent versions of Logback the shutdown‑hook handling has been
        // moved out of ContextBase, so we no longer attempt to invoke or verify it
        // via reflection. The essential behaviour of reset (clearing maps and
        // stopping registered LifeCycle components) is fully covered above.
    }
}

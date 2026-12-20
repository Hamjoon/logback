// Use this package and copy the imports your test needs.
package ch.qos.logback.core;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_isStarted_14_STest {

    @Test
    public void testIsStarted() {
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // By default a newly created ContextBase is not started.
        assertFalse("Context should not be started initially", context.isStarted());

        // Start the context and verify the state changes to started.
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Stop the context and verify the state reverts to not started.
        context.stop();
        assertFalse("Context should not be started after stop()", context.isStarted());
    }
}

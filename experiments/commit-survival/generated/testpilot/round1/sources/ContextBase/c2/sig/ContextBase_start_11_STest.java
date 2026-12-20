// Use this package and copy the imports your test needs.
package ch.qos.logback.core;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ContextBase#start()}.
 */
public class ContextBase_start_11_STest {

    @Test
    public void testStart() {
        // Arrange: create a fresh context
        ContextBase context = new ContextBase();

        // Pre‑conditions: nothing should be initialised before start()
        assertFalse("Context should not be started initially", context.isStarted());
        assertNull("Lock should be null before start()", context.getLock());
        assertNull("SequenceNumberGenerator should be null before start()", context.getSequenceNumberGenerator());
        assertNull("StatusManager should be null before start()", context.getStatusManager());
        assertNull("HOSTNAME property should be null before start()", context.getProperty(CoreConstants.HOSTNAME_KEY));

        // Act: start the context
        context.start();

        // Assert: core components are created and the context is marked as started
        assertTrue("Context should be started after start()", context.isStarted());
        assertNotNull("Lock must be initialised after start()", context.getLock());
        assertNotNull("SequenceNumberGenerator must be initialised after start()", context.getSequenceNumberGenerator());
        assertNotNull("StatusManager must be initialised after start()", context.getStatusManager());

        // The HOSTNAME property should be populated (non‑null and non‑empty)
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("HOSTNAME property should be set after start()", hostname);
        assertThat("HOSTNAME property should not be empty", hostname.trim().length(),
                Matchers.greaterThan(0));

        // Idempotence: a second call to start() must not replace existing components
        Object lockBefore = context.getLock();
        Object seqBefore = context.getSequenceNumberGenerator();
        Object statusBefore = context.getStatusManager();

        context.start(); // second invocation

        assertSame("Lock instance must remain the same after second start()", lockBefore, context.getLock());
        assertSame("SequenceNumberGenerator instance must remain the same after second start()", seqBefore,
                context.getSequenceNumberGenerator());
        assertSame("StatusManager instance must remain the same after second start()", statusBefore,
                context.getStatusManager());
    }
}

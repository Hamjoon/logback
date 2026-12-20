package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getPrefix()}.
 */
public class OnPrintStreamStatusListenerBase_getPrefix_3_SBTest {

    @Test
    public void testGetPrefix() {
        // Create a real‑method mock of the abstract class so that we can invoke
        // the concrete getPrefix()/setPrefix() implementation while stubbing any
        // abstract methods that are not needed for this test.
        OnPrintStreamStatusListenerBase listener =
                Mockito.mock(OnPrintStreamStatusListenerBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the prefix should be the empty string (as defined in the class).
        assertEquals("Default prefix should be empty", "", listener.getPrefix());

        // Change the prefix using the public setter and verify the getter reflects the change.
        String newPrefix = "myPrefix-";
        listener.setPrefix(newPrefix);
        assertEquals("Prefix should reflect the value set via setPrefix()", newPrefix, listener.getPrefix());
    }
}

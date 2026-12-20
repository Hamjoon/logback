package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getRetrospective()}.
 */
public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    @Test
    public void testGetRetrospective() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // For the purpose of this test the actual stream is irrelevant.
                return System.out;
            }
        };

        // 1. Verify the default retrospective value.
        // According to the current implementation the default is 300L.
        assertEquals("Default retrospective should be 300", 300L, listener.getRetrospective());

        // 2. Change the retrospective threshold and verify the getter reflects the change.
        long newRetrospective = 12_345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective should reflect the value set via setRetrospective",
                newRetrospective, listener.getRetrospective());
    }
}

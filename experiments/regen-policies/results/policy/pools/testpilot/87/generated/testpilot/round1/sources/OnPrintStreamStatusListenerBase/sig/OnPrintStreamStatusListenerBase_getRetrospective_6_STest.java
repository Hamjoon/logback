package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getRetrospective_6_STest {

    /**
     * Concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * that simply discards any output. This allows us to instantiate the class
     * and exercise the {@code getRetrospective()} accessor.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected void output(String s) {
            // No‑op: we are not interested in actual printing for this test.
        }
    }

    @Test
    public void testGetRetrospective() {
        DummyListener listener = new DummyListener();

        // By default the retrospective period should be zero.
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        // Change the retrospective value and verify the getter reflects the change.
        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective should reflect the value set via setRetrospective",
                newRetrospective, listener.getRetrospective());
    }
}

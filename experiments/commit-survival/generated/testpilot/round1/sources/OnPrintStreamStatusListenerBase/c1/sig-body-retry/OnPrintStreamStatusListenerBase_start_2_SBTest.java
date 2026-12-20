package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link OnPrintStreamStatusListenerBase#start()} behaviour with respect to the
 * {@code retrospectiveThreshold} handling.
 */
public class OnPrintStreamStatusListenerBase_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- scenario 1 : retrospectiveThreshold > 0  -----
        TestListener listenerWithRetrospective = new TestListener();
        setRetrospectiveThreshold(listenerWithRetrospective, 5); // > 0
        listenerWithRetrospective.start();

        // verify that the lifecycle flag is set
        assertTrue("Listener should be marked as started", listenerWithRetrospective.isStarted());
        // verify that retrospectivePrint() was invoked
        assertTrue("retrospectivePrint should have been called when threshold > 0",
                listenerWithRetrospective.isRetrospectivePrintCalled());

        // ----- scenario 2 : retrospectiveThreshold <= 0  -----
        TestListener listenerWithoutRetrospective = new TestListener();
        setRetrospectiveThreshold(listenerWithoutRetrospective, 0); // not > 0
        listenerWithoutRetrospective.start();

        // verify that the lifecycle flag is set
        assertTrue("Listener should be marked as started", listenerWithoutRetrospective.isStarted());
        // verify that retrospectivePrint() was NOT invoked
        assertFalse("retrospectivePrint should NOT be called when threshold <= 0",
                listenerWithoutRetrospective.isRetrospectivePrintCalled());
    }

    /**
     * Uses reflection to set the {@code retrospectiveThreshold} field of the base class,
     * because the field is not accessible from the test subclass.
     */
    private static void setRetrospectiveThreshold(OnPrintStreamStatusListenerBase listener,
                                                  int threshold) throws Exception {
        Field field = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThreshold");
        field.setAccessible(true);
        field.setInt(listener, threshold);
    }

    /**
     * Minimal concrete subclass that records whether {@code retrospectivePrint()} was invoked
     * and supplies a dummy {@link PrintStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean retrospectivePrintCalled = false;

        @Override
        protected void retrospectivePrint() {
            retrospectivePrintCalled = true;
        }

        @Override
        protected PrintStream getPrintStream() {
            // Discard any output – we only need a non‑null stream for the base class.
            return new PrintStream(OutputStream.nullOutputStream());
        }

        boolean isRetrospectivePrintCalled() {
            return retrospectivePrintCalled;
        }
    }
}

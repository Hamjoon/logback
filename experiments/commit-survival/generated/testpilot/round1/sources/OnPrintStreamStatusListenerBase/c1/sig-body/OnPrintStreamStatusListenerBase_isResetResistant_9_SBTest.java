package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isResetResistant_9_SBTest {

    // Minimal concrete implementation of the abstract base class
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void addStatusEvent(Status status) {}
    }

    @Test
    public void testIsResetResistant() {
        TestListener listener = new TestListener();

        // default value should be false
        assertFalse("resetResistant should be false by default", listener.isResetResistant());

        // after setting to true, the getter must reflect the change
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setter call", listener.isResetResistant());

        // setting back to false should also be reflected
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after resetting", listener.isResetResistant());
    }
}

package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code retrospectiveThresold}
     * field via a public getter and provides a concrete {@code getPrintStream()} implementation.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        public void onStatusChange(Status status) {
            // No‑op for testing purposes.
        }

        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless PrintStream for the test.
            return System.out;
        }

        public long getRetrospectiveThreshold() {
            return retrospectiveThresold;
        }
    }

    @Test
    public void testSetRetrospective() {
        TestListener listener = new TestListener();

        // default value should be 0
        assertThat("Default retrospective threshold", listener.getRetrospectiveThreshold(),
                Matchers.equalTo(0L));

        // set a positive value
        long positive = 5_000L;
        listener.setRetrospective(positive);
        assertThat("Positive retrospective threshold", listener.getRetrospectiveThreshold(),
                Matchers.equalTo(positive));

        // set zero explicitly
        listener.setRetrospective(0L);
        assertThat("Zero retrospective threshold", listener.getRetrospectiveThreshold(),
                Matchers.equalTo(0L));

        // set a negative value (the method does not validate the sign)
        long negative = -123L;
        listener.setRetrospective(negative);
        assertThat("Negative retrospective threshold", listener.getRetrospectiveThreshold(),
                Matchers.equalTo(negative));
    }
}

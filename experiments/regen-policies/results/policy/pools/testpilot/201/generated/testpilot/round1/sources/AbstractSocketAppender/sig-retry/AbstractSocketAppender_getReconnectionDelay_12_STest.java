package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_STest {

    /**
     * Verifies that {@link AbstractSocketAppender#getReconnectionDelay()} returns the
     * {@link Duration} instance that was previously supplied via {@code setReconnectionDelay}.
     * The test uses a minimal concrete subclass of {@link AbstractSocketAppender}
     * because the class under test is abstract.
     */
    @Test
    public void testGetReconnectionDelay() {
        // Arrange – create a concrete subclass with the required abstract methods.
        class ConcreteSocketAppender extends AbstractSocketAppender<Object> {
            @Override public String getRemoteHost() { return "localhost"; }
            @Override public int getPort() { return 0; }
            // The abstract method introduced in this version of Logback.
            @Override public AbstractSocketAppender.Protocol getPST() {
                return AbstractSocketAppender.Protocol.TCP;
            }
        }

        ConcreteSocketAppender appender = new ConcreteSocketAppender();

        // Define a known reconnection delay.
        Duration expectedDelay = new Duration(1234L); // 1.234 seconds

        // Act – set the delay and retrieve it.
        appender.setReconnectionDelay(expectedDelay);
        Duration actualDelay = appender.getReconnectionDelay();

        // Assert – the returned instance should be the same (or at least equal) to the one set.
        assertSame("The returned Duration should be the same instance that was set",
                expectedDelay, actualDelay);
        assertEquals("The milliseconds value of the Duration should match",
                expectedDelay.getMilliseconds(), actualDelay.getMilliseconds());
    }
}

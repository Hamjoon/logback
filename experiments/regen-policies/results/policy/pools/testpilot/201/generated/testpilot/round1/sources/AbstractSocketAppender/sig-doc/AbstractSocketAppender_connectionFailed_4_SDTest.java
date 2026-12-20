package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetAddress;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_connectionFailed_4_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that supplies the minimal
     * abstract method implementations required for the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        /** Expose the protected {@code connector} field for test manipulation. */
        void setConnector(SocketConnector connector) {
            this.connector = connector;
        }
    }

    @Test
    public void testConnectionFailed() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete appender, give it a context and a mock
        // connector, and make sure the reconnection delay is zero so the method
        // does not sleep.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        ContextBase context = new ContextBase();
        appender.setContext(context);
        // a zero‑delay prevents Thread.sleep inside connectionFailed
        appender.setReconnectionDelay(Duration.buildByMilliseconds(0));
        appender.start(); // initialise the internal status manager

        AbstractSocketAppender.SocketConnector mockConnector =
                Mockito.mock(AbstractSocketAppender.SocketConnector.class);
        appender.setConnector(mockConnector);

        IOException testException = new IOException("simulated connection failure");

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        appender.connectionFailed(mockConnector, testException);

        // --------------------------------------------------------------------
        // Assert – an error status containing the supplied exception must have
        // been added to the appender's status manager.
        // --------------------------------------------------------------------
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // there should be at least one error status
        assertThat(statusList, hasItem(
                both(hasProperty("level", equalTo(Status.ERROR)))
                        .and(hasProperty("throwable", sameInstance(testException)))
        ));

        // optionally verify that the message mentions a connection problem
        boolean messageMatches = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                        s.getMessage() != null &&
                        s.getMessage().toLowerCase().contains("connect"));
        assertTrue("Expected an error status mentioning a connection problem", messageMatches);
    }
}

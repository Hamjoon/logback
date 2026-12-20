package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_start_1_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * records whether {@code createSocket} was invoked and with which arguments.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // flags used by the test
        boolean createSocketCalled = false;
        String hostPassed;
        int portPassed;
        Socket socketToReturn = Mockito.mock(Socket.class);

        @Override
        protected Socket createSocket(String host, int port) throws IOException {
            createSocketCalled = true;
            hostPassed = host;
            portPassed = port;
            return socketToReturn;
        }

        /* --------------------------------------------------------------------- *
         *  The abstract methods that {@link AbstractSocketAppender} requires.   *
         * --------------------------------------------------------------------- */

        // AbstractSocketAppender (via AppenderBase) requires an implementation of
        // the append method. For the purpose of this test the method does nothing.
        @Override
        protected void append(Object eventObject) {
            // no‑op – we are only interested in the start() logic
        }

        // In the version of Logback used for the kata AbstractSocketAppender declares
        // an abstract method getPST(). The concrete return type is not relevant for the
        // test, therefore we simply return null.
        @Override
        public Object getPST() {
            return null;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Successful start – remoteHost and port are set
        // -------------------------------------------------
        TestSocketAppender goodAppender = new TestSocketAppender();
        goodAppender.setRemoteHost("localhost");   // use the public setter
        goodAppender.setPort(12345);               // use the public setter
        goodAppender.start();

        assertTrue("Appender should be started when configuration is valid", goodAppender.isStarted());
        assertTrue("createSocket should have been called", goodAppender.createSocketCalled);
        assertEquals("localhost", goodAppender.hostPassed);
        assertEquals(12345, goodAppender.portPassed);

        // -------------------------------------------------
        // Failure start – remoteHost is missing
        // -------------------------------------------------
        TestSocketAppender badAppender = new TestSocketAppender();
        // intentionally do NOT set remoteHost or port
        badAppender.start();

        assertFalse("Appender must not start when remoteHost is missing", badAppender.isStarted());

        List<Status> statusList = badAppender.getStatusManager().getCopyOfStatusList();
        // there should be at least one error status
        assertThat("At least one error status should be recorded", statusList,
                hasItem(hasProperty("level", equalTo(Status.ERROR))));

        // verify that the error message mentions the missing remote host
        boolean hostErrorFound = statusList.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("No remote host"));
        assertTrue("Error message should mention missing remote host", hostErrorFound);
    }
}

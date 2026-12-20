package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.InOrder;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code stop()} method of {@link SyslogAppenderBase}.
 */
public class SyslogAppenderBase_stop_15_STest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it for testing. The generic type is {@code Object} because the
     * {@code Layout} we provide works with any object.
     */
    private static class ConcreteSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        @Override
        public void start() {
            // Override to avoid the real start logic (which would try to open a socket).
            // We only need the appender to be marked as started.
            super.started = true;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create the appender and inject mocked resources
        // --------------------------------------------------------------------
        ConcreteSyslogAppender appender = new ConcreteSyslogAppender();

        // a dummy layout – required by the base class but never used in this test
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = mock(Layout.class);
        appender.setLayout(dummyLayout);

        // mock the socket and output stream that the appender would close
        Socket mockSocket = mock(Socket.class);
        OutputStream mockOutput = mock(OutputStream.class);

        // inject the mocks via reflection (the fields are protected in the
        // SyslogAppenderBase hierarchy)
        Field socketField = SyslogAppenderBase.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field outputField = SyslogAppenderBase.class.getDeclaredField("outputStream");
        outputField.setAccessible(true);
        outputField.set(appender, mockOutput);

        // Mark the appender as started – this is what stop() checks before cleaning up
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        appender.stop();

        // --------------------------------------------------------------------
        // Assert – verify that resources were closed and the appender is stopped
        // --------------------------------------------------------------------
        // The socket and output stream must be closed exactly once, in any order.
        InOrder inOrder = inOrder(mockOutput, mockSocket);
        inOrder.verify(mockOutput).flush();
        inOrder.verify(mockOutput).close();
        inOrder.verify(mockSocket).close();

        // The appender must report that it is no longer started.
        assertThat("Appender should be stopped after stop()", appender.isStarted(), is(false));
    }
}

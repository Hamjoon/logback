package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests the {@link AbstractSocketAppender#stop()} implementation.
 */
public class AbstractSocketAppender_stop_2_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that allows us to inject a mock {@link Socket} and {@link Writer}
     * for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Helper methods to inject mocked resources via reflection
        // -----------------------------------------------------------------
        void setSocket(Socket socket) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("socket");
                f.setAccessible(true);
                f.set(this, socket);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void setWriter(Writer writer) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("writer");
                f.setAccessible(true);
                f.set(this, writer);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // Abstract methods – they are not used in this test, so we return
        // harmless defaults.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public String getRemoteHostName() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // a trivial transformer that returns the event unchanged
            return new PreSerializationTransformer<Object>() {
                @Override
                public Object transform(Object event) {
                    return event;
                }
            };
        }

        @Override
        public void start() {
            // we deliberately avoid the real start logic (which would try to
            // open a socket). Just set the started flag.
            this.started = true;
        }
    }

    @Test
    public void testStop() throws IOException {
        // Arrange – create the appender and inject mocked resources
        TestSocketAppender appender = new TestSocketAppender();

        Socket mockSocket = Mockito.mock(Socket.class);
        Writer mockWriter = Mockito.mock(Writer.class);

        appender.setSocket(mockSocket);
        appender.setWriter(mockWriter);
        appender.start(); // set started flag to true

        // Act – invoke the method under test
        appender.stop();

        // Assert – verify that resources are closed and the appender is stopped
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockWriter, Mockito.times(1)).close();
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());

        // Calling stop a second time must be safe (no additional close attempts)
        appender.stop();
        Mockito.verifyNoMoreInteractions(mockSocket, mockWriter);
    }
}

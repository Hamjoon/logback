package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.time.Duration;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_stop_2_SBDTest {

    // Minimal concrete implementation of the abstract class
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public Duration getConnectionTimeout() {
            return null;
        }

        @Override
        public RemoteHostResolver getRemoteHostResolver() {
            return null;
        }

        @Override
        public Encoder<Object> getEncoder() {
            return null;
        }

        @Override
        public LayoutWrappingEncoder<Object> getLayout() {
            return null;
        }

        // Newer Logback versions use this name
        @Override
        public PreSerializationTransformer<Object> getPreSerializationTransformer() {
            return null;
        }

        // Older Logback versions still declare this abstract method
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();

        // Mock the socket and the task that AbstractSocketAppender uses
        Socket socketMock = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> taskMock = (Future<Object>) Mockito.mock(Future.class);

        // Inject mocks into the appender via reflection (fields are private)
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, socketMock);

        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        taskField.set(appender, taskMock);

        // Force the appender into the "started" state
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);
        assertTrue(appender.isStarted());

        // Act
        appender.stop();

        // Assert
        // Verify that the socket was closed quietly via CloseUtil (which calls socket.close())
        Mockito.verify(socketMock, Mockito.times(1)).close();

        // Verify that the task was cancelled with interrupt = true
        Mockito.verify(taskMock, Mockito.times(1)).cancel(true);

        // After stop, the appender should no longer be started
        assertFalse(appender.isStarted());
    }
}

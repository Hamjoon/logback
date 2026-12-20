package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.OutputStream;
import java.io.IOException;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_SBTest {

    /**
     * A minimal concrete subclass that exposes the protected {@code outputStream}
     * field for verification.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        OutputStream getOutputStream() {
            return this.outputStream;
        }
    }

    @Test
    public void testSetOutputStream() throws IOException {
        // Arrange – create the appender and two mock streams
        TestAppender appender = new TestAppender();

        OutputStream oldStream = Mockito.mock(OutputStream.class);
        OutputStream newStream = Mockito.mock(OutputStream.class);

        // Act – set the first stream
        appender.setOutputStream(oldStream);
        // Assert – the appender now holds the old stream
        assertSame(oldStream, appender.getOutputStream());

        // Act – set a new stream, which should close the previous one
        appender.setOutputStream(newStream);

        // Assert – the old stream was closed exactly once
        Mockito.verify(oldStream, Mockito.times(1)).close();

        // Assert – the appender now holds the new stream
        assertSame(newStream, appender.getOutputStream());
    }
}

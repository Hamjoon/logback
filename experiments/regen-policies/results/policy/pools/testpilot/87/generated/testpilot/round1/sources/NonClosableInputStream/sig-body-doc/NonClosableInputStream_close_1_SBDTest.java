package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import java.io.InputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NonClosableInputStream#close()}.
 * The method is expected to ignore the close request and leave the wrapped
 * {@link InputStream} open.
 */
public class NonClosableInputStream_close_1_SBDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that records close() invocations.
        InputStream delegate = Mockito.mock(InputStream.class);
        // Configure read() to return a deterministic value so the stream can still be used after close().
        Mockito.when(delegate.read()).thenReturn(42).thenReturn(-1);

        // Wrap the mock with NonClosableInputStream.
        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close() on the wrapper.
        nonClosable.close();

        // Assert: the underlying stream's close() must never have been called.
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, verify that the stream is still functional after the (ignored) close().
        int firstByte = nonClosable.read();
        int secondByte = nonClosable.read();

        assertThat(firstByte, is(42));
        assertThat(secondByte, is(-1));
    }
}

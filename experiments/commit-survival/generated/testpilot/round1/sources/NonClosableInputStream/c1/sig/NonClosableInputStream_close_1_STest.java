package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

/**
 * Tests for {@link NonClosableInputStream#close()}.
 * The expectation is that invoking {@code close()} on a {@code NonClosableInputStream}
 * does **not** close the wrapped {@link InputStream}.
 */
public class NonClosableInputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that records interactions.
        InputStream delegate = Mockito.mock(InputStream.class);
        // Stub a simple read operation to ensure the stream remains usable after close().
        Mockito.when(delegate.read()).thenReturn(42);

        // Wrap the mock with NonClosableInputStream.
        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: call close on the wrapper.
        nonClosable.close();

        // Assert: the underlying stream's close() must never have been invoked.
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, verify that the stream is still functional after the wrapper's close().
        int readResult = nonClosable.read();
        assertThat("Stream should still be readable after wrapper close()", readResult, is(42));

        // Verify that the delegate's read() was indeed called.
        Mockito.verify(delegate, Mockito.times(1)).read();
    }
}

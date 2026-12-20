package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;

/**
 * Tests for {@link NonClosableInputStream#close()}.
 * The method is intentionally a no‑op, so we verify that it does not
 * delegate the close call to the wrapped {@link InputStream} and that
 * the stream remains usable after the call.
 */
public class NonClosableInputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: a mock InputStream that returns a known byte and tracks close()
        InputStream delegate = Mockito.mock(InputStream.class);
        Mockito.when(delegate.read()).thenReturn(0x5A); // arbitrary byte value

        NonClosableInputStream wrapper = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper
        wrapper.close();

        // Assert: the delegate's close() must never have been called
        Mockito.verify(delegate, Mockito.never()).close();

        // And the wrapper must still be functional (read should delegate correctly)
        int readByte = wrapper.read();
        assertEquals("Wrapper should still delegate reads after close()", 0x5A, readByte);
    }
}

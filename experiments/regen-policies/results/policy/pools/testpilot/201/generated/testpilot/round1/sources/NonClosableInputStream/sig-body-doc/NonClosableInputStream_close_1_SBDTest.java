package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link NonClosableInputStream#close()}.
 */
public class NonClosableInputStream_close_1_SBDTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that we can verify interactions on
        InputStream delegate = mock(InputStream.class);
        // The delegate should behave normally for read operations; we don't need them for this test
        when(delegate.read()).thenReturn(-1);

        // Wrap the mock with NonClosableInputStream
        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must NOT have been called
        verify(delegate, never()).close();

        // Additionally, ensure that other operations still delegate correctly
        int readResult = nonClosable.read();
        assertEquals(-1, readResult);
        verify(delegate, times(1)).read();
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link NonClosableInputStream#close()}.
 * The expectation is that invoking {@code close()} on the wrapper does NOT delegate
 * the call to the underlying {@link InputStream}.
 */
public class NonClosableInputStream_close_1_SBDTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockInput = Mockito.mock(InputStream.class);
        NonClosableInputStream wrapper = new NonClosableInputStream(mockInput);

        // Act: invoke close on the wrapper
        wrapper.close();

        // Assert: verify that the underlying stream's close() was never called
        Mockito.verify(mockInput, Mockito.never()).close();

        // Additionally, ensure that other operations still delegate correctly.
        // For example, read() should be delegated.
        Mockito.when(mockInput.read()).thenReturn(42);
        int result = wrapper.read();
        assertThat(result, is(42));
        Mockito.verify(mockInput, Mockito.times(1)).read();
    }
}

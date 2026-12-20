package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class NonClosableInputStream_close_1_SDTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and define its behavior
        InputStream mockInput = Mockito.mock(InputStream.class);
        Mockito.when(mockInput.read()).thenReturn(42);

        // Act: wrap the mock with NonClosableInputStream and perform a read
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);
        int firstRead = nonClosable.read();
        assertThat(firstRead, Matchers.is(42));

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: verify that the underlying stream's close() was never called
        Mockito.verify(mockInput, Mockito.never()).close();

        // Additional check: the underlying stream should still be usable after wrapper close
        Mockito.when(mockInput.read()).thenReturn(43);
        int secondRead = nonClosable.read();
        assertThat(secondRead, Matchers.is(43));
    }
}

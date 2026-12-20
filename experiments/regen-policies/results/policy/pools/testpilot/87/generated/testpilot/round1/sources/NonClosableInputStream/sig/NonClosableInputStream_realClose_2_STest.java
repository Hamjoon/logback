package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.IOException;

/**
 * Tests for {@link NonClosableInputStream#realClose()}.
 */
public class NonClosableInputStream_realClose_2_STest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockDelegate = Mockito.mock(InputStream.class);
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockDelegate);

        // Act: invoke the realClose method
        nonClosable.realClose();

        // Assert: the underlying stream's close method should have been called exactly once
        Mockito.verify(mockDelegate, Mockito.times(1)).close();

        // Additionally, ensure that subsequent calls to realClose also delegate to close()
        nonClosable.realClose();
        Mockito.verify(mockDelegate, Mockito.times(2)).close();
    }
}

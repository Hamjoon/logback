package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import java.io.InputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NonClosableInputStream#realClose()}.
 */
public class NonClosableInputStream_realClose_2_STest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockDelegate = Mockito.mock(InputStream.class);
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockDelegate);

        // No interaction with the delegate should have happened yet
        Mockito.verify(mockDelegate, Mockito.never()).close();

        // Act: invoke the realClose method
        nonClosable.realClose();

        // Assert: the delegate's close method must have been called exactly once
        Mockito.verify(mockDelegate, Mockito.times(1)).close();
    }
}

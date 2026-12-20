package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import org.mockito.Mockito;

public class NonClosableInputStream_close_1_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream and stub its read behaviour
        InputStream mockIn = Mockito.mock(InputStream.class);
        Mockito.when(mockIn.read()).thenReturn(42).thenReturn(-1); // return a byte then EOF

        NonClosableInputStream wrapper = new NonClosableInputStream(mockIn);

        // Act: invoke close on the wrapper
        wrapper.close();

        // Assert: the underlying stream's close() must NOT have been called
        Mockito.verify(mockIn, Mockito.never()).close();

        // Additionally, the wrapper should still be usable after close()
        int firstByte = wrapper.read();
        int secondByte = wrapper.read();

        assertEquals(42, firstByte);
        assertEquals(-1, secondByte);

        // Verify that the underlying stream's read() was delegated correctly
        Mockito.verify(mockIn, Mockito.times(2)).read();
    }
}

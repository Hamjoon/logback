package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Compressor#toString()}.
 */
public class Compressor_toString_6_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a temporary file and a mock ContextAwareBase
        File tempFile = File.createTempFile("compressor-test", ".log");
        tempFile.deleteOnExit();

        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);

        // Act: instantiate the Compressor with the correct CompressionMode and invoke toString()
        Compressor compressor = new Compressor(tempFile, CompressionMode.GZIP, mockContext);
        String result = compressor.toString();

        // Assert: the string representation should contain the file name in the expected format
        String expected = "Compressor[" + tempFile.getName() + "]";
        assertEquals("Compressor#toString() did not return the expected format", expected, result);
    }
}

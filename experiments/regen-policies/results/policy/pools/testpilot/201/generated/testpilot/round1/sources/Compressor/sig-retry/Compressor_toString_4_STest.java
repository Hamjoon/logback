package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link Compressor#toString()}.
 */
public class Compressor_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a Compressor with known values
        String fileNamePattern = "log-%d{yyyy-MM-dd}.%i.gz";
        CompressionMode compressionMode = CompressionMode.GZIP; // use the proper enum
        String fileName = "log.txt";
        ContextAwareBase context = new ContextAwareBase();

        Compressor compressor = new Compressor(fileNamePattern, compressionMode, fileName, context);

        // Act: obtain the string representation
        String result = compressor.toString();

        // Assert: the result should contain the values supplied to the constructor
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the file name pattern, compression mode and file name",
                result,
                Matchers.allOf(
                        Matchers.containsString(fileNamePattern),
                        Matchers.containsString(compressionMode.name().toLowerCase()),
                        Matchers.containsString(fileName)
                ));
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convert_10_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a Logback context and a FileNamePattern that contains the %i token.
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%i.txt", context);
        // In older Logback versions the pattern does not need an explicit start() call.
        // The internal converter chain will be built lazily when convert() is invoked.

        // Act: convert an Integer (the index) into a file name.
        String result = fileNamePattern.convert(42);

        // Assert: the %i token should be replaced by the integer value.
        assertEquals("log-42.txt", result);
    }
}

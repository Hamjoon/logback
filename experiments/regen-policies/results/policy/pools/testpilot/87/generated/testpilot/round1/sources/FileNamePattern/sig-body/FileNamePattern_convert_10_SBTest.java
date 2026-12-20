package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_convert_10_SBTest {

    @Test
    public void testConvert() throws ScanException {
        // Arrange: create a minimal Logback context and a FileNamePattern that contains only a literal.
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("mylog.log", context);

        // Act: invoke convert with a null argument (the argument is ignored for a literal pattern).
        String resultWithNull = fileNamePattern.convert(null);

        // Act again: invoke convert with a non‑null argument to prove the argument is truly ignored.
        String resultWithObject = fileNamePattern.convert(new Object());

        // Assert: both results must be exactly the literal pattern supplied at construction time.
        assertEquals("mylog.log", resultWithNull);
        assertEquals("mylog.log", resultWithObject);
    }
}

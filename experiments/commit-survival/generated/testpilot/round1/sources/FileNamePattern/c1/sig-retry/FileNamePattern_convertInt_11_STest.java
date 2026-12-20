package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#convertInt(int)}.
 *
 * The {@code convertInt} method replaces the {@code %i} placeholder in the
 * pattern with the supplied integer, applying any width/zero‑padding
 * specifications. Therefore the expected result is the *full* file name,
 * not just the integer string.
 */
public class FileNamePattern_convertInt_11_STest {

    @Test
    public void testConvertInt() {
        // a mock Context is sufficient – FileNamePattern does not use it for the conversion itself
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 1) Pattern without any padding specification – the integer should be
        //    inserted as‑is.
        // -----------------------------------------------------------------
        FileNamePattern noPadPattern = new FileNamePattern("log-%i.txt", mockContext);
        assertEquals("log-7.txt",   noPadPattern.convertInt(7));
        assertEquals("log-42.txt",  noPadPattern.convertInt(42));
        assertEquals("log-123.txt", noPadPattern.convertInt(123));

        // -----------------------------------------------------------------
        // 2) Pattern with a width specifier (e.g. %5i) – the integer should be
        //    left‑padded with zeros to the requested width.
        // -----------------------------------------------------------------
        FileNamePattern paddedPattern = new FileNamePattern("log-%5i.txt", mockContext);
        assertEquals("log-00007.txt", paddedPattern.convertInt(7));
        assertEquals("log-00042.txt", paddedPattern.convertInt(42));
        assertEquals("log-00123.txt", paddedPattern.convertInt(123));
        assertEquals("log-12345.txt", paddedPattern.convertInt(12345)); // exactly the width, no extra padding
    }
}

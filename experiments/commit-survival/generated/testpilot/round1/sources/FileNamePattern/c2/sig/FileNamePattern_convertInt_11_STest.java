package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#convertInt(int)}.
 */
public class FileNamePattern_convertInt_11_STest {

    @Test
    public void testConvertInt() {
        // Arrange: create a mock Context (FileNamePattern only needs a non‑null Context)
        Context mockContext = Mockito.mock(Context.class);

        // Use a simple pattern that contains the integer token %i.
        // The concrete pattern does not affect the conversion logic – we only need a valid pattern.
        FileNamePattern fileNamePattern = new FileNamePattern("%i.log", mockContext);

        // Act: convert a few integer values.
        String resultZero = fileNamePattern.convertInt(0);
        String resultPositive = fileNamePattern.convertInt(123);
        String resultNegative = fileNamePattern.convertInt(-7);

        // Assert: the conversion should produce the plain decimal representation of the integer.
        assertEquals("0", resultZero);
        assertEquals("123", resultPositive);
        assertEquals("-7", resultNegative);
    }
}

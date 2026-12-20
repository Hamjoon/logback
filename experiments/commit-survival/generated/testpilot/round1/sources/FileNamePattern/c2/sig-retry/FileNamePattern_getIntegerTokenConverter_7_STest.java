package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#getIntegerTokenConverter()}.
 */
public class FileNamePattern_getIntegerTokenConverter_7_STest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange: create a FileNamePattern that contains the %i token.
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("log-%i.txt", mockContext);

        // Act: obtain the integer token converter.
        Converter<?> converter = fileNamePattern.getIntegerTokenConverter();

        // Assert: the converter must be non‑null and of the expected inner class type.
        assertNotNull("The integer token converter should not be null", converter);
        assertEquals(
                "ch.qos.logback.core.rolling.helper.FileNamePattern$IntegerTokenConverter",
                converter.getClass().getName()
        );

        // Additionally verify that the converter correctly converts an Integer value.
        @SuppressWarnings("unchecked")
        Converter<Integer> intConverter = (Converter<Integer>) converter;
        String converted = intConverter.convert(42);
        assertEquals("The converter should return the string representation of the integer",
                "42", converted);
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_STest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange – a pattern that contains the integer token %i
        Context context = new ContextBase();
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);

        // Act
        Converter<?> converter = patternWithInt.getIntegerTokenConverter();

        // Assert – the converter should be present and be the expected type
        assertNotNull("IntegerTokenConverter should be returned for pattern containing %i", converter);
        // The concrete class may be an inner class or a top‑level class; we only require that its simple name is
        // "IntegerTokenConverter" and that it implements Converter.
        assertEquals("IntegerTokenConverter", converter.getClass().getSimpleName());
        assertTrue("Returned object should implement Converter", converter instanceof Converter);

        // Arrange – a pattern that does NOT contain the integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);

        // Act & Assert – the method should return null when %i is absent
        assertNull(
                "IntegerTokenConverter should be null for pattern without %i",
                patternWithoutInt.getIntegerTokenConverter()
        );
    }
}

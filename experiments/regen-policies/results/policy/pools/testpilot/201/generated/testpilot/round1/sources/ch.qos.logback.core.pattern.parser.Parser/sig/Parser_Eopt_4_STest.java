package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_Eopt_4_STest {

    @Test
    public void testEopt() throws ScanException {
        // The pattern contains a format modifier (left‑pad, minimum width 5)
        // which is processed by the internal Eopt() method of Parser.
        String pattern = "%-5level";

        Parser parser = new Parser(pattern);
        List<Converter<?>> converters = parser.parse();

        // The pattern should be parsed into a single converter.
        assertEquals("Exactly one converter should be produced", 1, converters.size());

        Converter<?> converter = converters.get(0);
        assertNotNull("Converter must not be null", converter);

        // Verify that the format information (produced by Eopt) is correct.
        FormatInfo formatInfo = converter.getFormatInfo();
        assertNotNull("FormatInfo must be present", formatInfo);
        assertEquals("Minimum width should be 5", 5, formatInfo.getMin());
        assertTrue("Left‑pad flag should be true for '-'", formatInfo.isLeftPad());
        // No maximum width is specified, so it should be Integer.MAX_VALUE.
        assertEquals("Maximum width should be unlimited", Integer.MAX_VALUE, formatInfo.getMax());
    }
}

package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws Exception {
        // A simple literal pattern – no conversion specifiers.
        Parser parser = new Parser("abc");

        // Invoke the method under test. The return type is an internal class,
        // so we keep the reference as Object.
        Object node = parser.SINGLE();

        // The node must be non‑null.
        assertNotNull("SINGLE() should return a non‑null node", node);

        // -----------------------------------------------------------------
        // Access the private fields of the internal FormattingNode via reflection.
        // -----------------------------------------------------------------
        Class<?> nodeClass = node.getClass();

        // ---- converter -------------------------------------------------
        Field converterField = nodeClass.getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converter = converterField.get(node);
        assertNotNull("converter field should not be null", converter);
        assertTrue("Converter should be an instance of LiteralConverter",
                converter instanceof LiteralConverter);

        // The literal converter should return the original text when asked to convert.
        // The convert method accepts an ILoggingEvent; passing null is acceptable for literals.
        LiteralConverter literalConverter = (LiteralConverter) converter;
        assertEquals("Converter should emit the original literal text",
                "abc", literalConverter.convert(null));

        // ---- formatInfo ------------------------------------------------
        Field formatInfoField = nodeClass.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object formatInfo = formatInfoField.get(node);
        assertNotNull("FormatInfo should be present", formatInfo);

        // The formatInfo class is public (ch.qos.logback.core.pattern.parser.FormattingInfo)
        // so we can cast it safely.
        FormattingInfo fi = (FormattingInfo) formatInfo;

        // Verify that the default formatting information is untouched (no padding, no truncation).
        assertEquals("Default minimum width should be 0", 0, fi.getMin());
        assertEquals("Default maximum width should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, fi.getMax());
        assertFalse("Default left‑pad flag should be false", fi.isLeftPad());
    }
}

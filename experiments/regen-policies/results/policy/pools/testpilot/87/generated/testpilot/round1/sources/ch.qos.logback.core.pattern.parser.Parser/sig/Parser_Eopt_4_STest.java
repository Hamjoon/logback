package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_Eopt_4_STest {

    @Test
    public void testEopt() throws Exception {
        // Pattern containing a left‑aligned minimum width modifier
        Parser parser = new Parser("%-5level");

        // Move the parser's cursor just after the leading '%' so that Eopt() can be called directly.
        Field iField = Parser.class.getDeclaredField("i");
        iField.setAccessible(true);
        iField.setInt(parser, 1); // index now points at '-' (the first char after '%')

        // Invoke the package‑private method Eopt()
        Parser.Node node = parser.Eopt();

        // Basic sanity checks
        assertNotNull("Eopt should return a non‑null node", node);

        // The node holds a FormatInfo instance describing the formatting options.
        Field formatInfoField = node.getClass().getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        FormatInfo formatInfo = (FormatInfo) formatInfoField.get(node);
        assertNotNull("Node should contain a FormatInfo object", formatInfo);

        // Verify that the left‑align flag and minimum width have been parsed correctly.
        assertTrue("Left‑align flag should be true for '-'", formatInfo.isLeftAligned());
        assertEquals("Minimum width should be parsed as 5", 5, formatInfo.getMinLength());

        // When no maximum width is supplied, Logback uses Integer.MAX_VALUE as the default.
        assertEquals("Maximum width should default to Integer.MAX_VALUE",
                Integer.MAX_VALUE, formatInfo.getMaxLength());
    }
}

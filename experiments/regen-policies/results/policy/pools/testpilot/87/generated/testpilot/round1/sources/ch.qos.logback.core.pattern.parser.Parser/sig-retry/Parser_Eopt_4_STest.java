package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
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
        // The return type of Eopt() is an internal node class that is not public.
        // We therefore capture it as an Object.
        Object node = parser.Eopt();

        // Basic sanity checks
        assertNotNull("Eopt should return a non‑null node", node);

        // The node holds a FormatInfo instance describing the formatting options.
        Field formatInfoField = node.getClass().getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        FormatInfo formatInfo = (FormatInfo) formatInfoField.get(node);
        assertNotNull("Node should contain a FormatInfo object", formatInfo);

        // Use reflection to read the internal fields of FormatInfo.
        // This works regardless of the exact accessor method names in the library version.
        Field leftAlignField = FormatInfo.class.getDeclaredField("leftAlign");
        leftAlignField.setAccessible(true);
        boolean leftAligned = (boolean) leftAlignField.get(formatInfo);
        assertTrue("Left‑align flag should be true for '-'", leftAligned);

        Field minLengthField = FormatInfo.class.getDeclaredField("minLength");
        minLengthField.setAccessible(true);
        int minLength = (int) minLengthField.get(formatInfo);
        assertEquals("Minimum width should be parsed as 5", 5, minLength);

        Field maxLengthField = FormatInfo.class.getDeclaredField("maxLength");
        maxLengthField.setAccessible(true);
        int maxLength = (int) maxLengthField.get(formatInfo);
        // When no maximum width is supplied, Logback uses Integer.MAX_VALUE as the default.
        assertEquals("Maximum width should default to Integer.MAX_VALUE",
                Integer.MAX_VALUE, maxLength);
    }
}

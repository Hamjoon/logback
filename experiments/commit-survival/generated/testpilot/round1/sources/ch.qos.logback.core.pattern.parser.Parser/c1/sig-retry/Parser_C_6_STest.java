package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_C_6_STest {

    @Test
    public void testC() throws Exception {
        // Create a parser with a pattern that contains the %C conversion word.
        Parser parser = new Parser("%C");

        // Invoke the method under test. The concrete return type is an inner
        // class of Parser (FormattingNode), but we avoid a direct reference
        // to keep the test compatible with all Logback versions.
        Parser.Node node = parser.C();

        // Verify that a node is returned.
        assertNotNull("C() should return a non‑null node", node);

        // -----------------------------------------------------------------
        // Verify the converter class name.
        // -----------------------------------------------------------------
        Method getConverterClassName = node.getClass()
                .getMethod("getConverterClassName");
        String actualConverter = (String) getConverterClassName.invoke(node);
        String expectedConverter = "ch.qos.logback.classic.pattern.ClassOfCallerConverter";
        assertEquals("Converter class name for %C is incorrect",
                expectedConverter, actualConverter);

        // -----------------------------------------------------------------
        // Verify the FormatInfo (default min/max width).
        // -----------------------------------------------------------------
        Method getFormatInfo = node.getClass()
                .getMethod("getFormatInfo");
        Object formatInfo = getFormatInfo.invoke(node);
        assertNotNull("FormatInfo should not be null", formatInfo);

        Method getMin = formatInfo.getClass()
                .getMethod("getMin");
        Method getMax = formatInfo.getClass()
                .getMethod("getMax");

        assertEquals("Default min width should be 0",
                0, (int) getMin.invoke(formatInfo));
        assertEquals("Default max width should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, (int) getMax.invoke(formatInfo));

        // -----------------------------------------------------------------
        // Verify that there is no next sibling node.
        // -----------------------------------------------------------------
        Method getNext = node.getClass()
                .getMethod("getNext");
        Object next = getNext.invoke(node);
        assertNull("Next node should be null for a single conversion", next);
    }
}

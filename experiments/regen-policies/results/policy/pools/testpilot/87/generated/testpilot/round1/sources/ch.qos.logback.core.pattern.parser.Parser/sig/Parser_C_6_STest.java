package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests the {@code Parser#C()} method which creates a formatting node for the
 * {@code %C} conversion word (class of caller).
 */
public class Parser_C_6_STest {

    @Test
    public void testC() throws ScanException, NoSuchFieldException, IllegalAccessException {
        // Initialise a parser with a pattern that contains the %C conversion word.
        Parser parser = new Parser("%C");

        // Invoke the method under test.
        Parser.FormattingNode node = parser.C();

        // Basic sanity checks.
        assertNotNull("The returned FormattingNode must not be null", node);

        // Use reflection to obtain the private fields of FormattingNode.
        Field converterField = Parser.FormattingNode.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converterObj = converterField.get(node);
        assertNotNull("The converter inside the FormattingNode must not be null", converterObj);
        assertTrue("Converter must be an instance of ch.qos.logback.core.pattern.Converter",
                converterObj instanceof Converter);

        // The concrete converter class for %C is expected to be a ClassOfCallerConverter
        // (the exact package differs between core and classic, so we only check the name).
        String converterClassName = converterObj.getClass().getSimpleName();
        assertThat("Converter class name should indicate a ClassOfCaller converter",
                converterClassName, Matchers.containsString("ClassOfCaller"));

        // Verify that the default FormatInfo is used (no min/max width, left alignment false).
        Field formatInfoField = Parser.FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object formatInfoObj = formatInfoField.get(node);
        assertNotNull("FormatInfo must not be null", formatInfoObj);
        assertTrue("FormatInfo must be an instance of FormatInfo",
                formatInfoObj instanceof FormatInfo);
        FormatInfo formatInfo = (FormatInfo) formatInfoObj;
        assertEquals("Default FormatInfo should be used", FormatInfo.getDefaultFormatInfo(), formatInfo);
    }
}

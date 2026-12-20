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
 *
 * The original test referred to a non‑existent inner class {@code FormattingNode}
 * and to a removed {@code FormatInfo.getDefaultFormatInfo()} method.  This
 * version adapts to the current Logback API:
 *
 * <ul>
 *   <li>The node returned by {@code Parser#C()} is an instance of the
 *       package‑private inner class {@code FormattingInfo} (the name changed
 *       from {@code FormattingNode} in newer releases).</li>
 *   <li>The default {@code FormatInfo} is obtained by constructing a new
 *       {@code FormatInfo} with its no‑arg constructor, which yields the same
 *       default values as the historic {@code getDefaultFormatInfo()}.</li>
 * </ul>
 */
public class Parser_C_6_STest {

    @Test
    public void testC() throws ScanException, NoSuchFieldException, IllegalAccessException {
        // Initialise a parser with a pattern that contains the %C conversion word.
        Parser parser = new Parser("%C");

        // Invoke the method under test. The concrete return type is a package‑private
        // inner class (named FormattingInfo in current Logback versions).  We keep the
        // reference as Object to avoid compile‑time coupling to that class.
        Object node = parser.C();

        // Basic sanity checks.
        assertNotNull("The returned node must not be null", node);
        assertTrue("Node should be an instance of the expected inner class",
                node.getClass().getSimpleName().equals("FormattingInfo")
                        || node.getClass().getSimpleName().equals("FormattingNode"));

        // Use reflection to obtain the private fields of the node.
        Field converterField = node.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converterObj = converterField.get(node);
        assertNotNull("The converter inside the node must not be null", converterObj);
        assertTrue("Converter must be an instance of ch.qos.logback.core.pattern.Converter",
                converterObj instanceof Converter);

        // The concrete converter class for %C is expected to be a ClassOfCallerConverter
        // (the exact package differs between core and classic, so we only check the name).
        String converterClassName = converterObj.getClass().getSimpleName();
        assertThat("Converter class name should indicate a ClassOfCaller converter",
                converterClassName, Matchers.containsString("ClassOfCaller"));

        // Verify that the default FormatInfo is used (no min/max width, left alignment false).
        Field formatInfoField = node.getClass().getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        Object formatInfoObj = formatInfoField.get(node);
        assertNotNull("FormatInfo must not be null", formatInfoObj);
        assertTrue("FormatInfo must be an instance of FormatInfo",
                formatInfoObj instanceof FormatInfo);
        FormatInfo formatInfo = (FormatInfo) formatInfoObj;

        // Default values as defined by FormatInfo's no‑arg constructor.
        assertEquals("Default min length should be 0", 0, formatInfo.getMinLength());
        assertEquals("Default max length should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, formatInfo.getMaxLength());
        assertFalse("Default left alignment should be false", formatInfo.isLeftAligned());
    }
}

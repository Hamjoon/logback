package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal conversion with a single child</li>
 *   <li>conversion with a chain of children</li>
 *   <li>behaviour when no child is set</li>
 *   <li>getter / setter for the child converter</li>
 *   <li>the {@code toString()} representation (including formattingInfo)</li>
 *   <li>verification that {@code transform(..)} is invoked exactly once</li>
 * </ul>
 *
 * <p>Only concrete classes that can be instantiated from the public API are used.
 * No external mocking framework is required.
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link CompositeConverter} that upper‑cases the intermediate
     * string returned by its children.  It also records how many times {@code transform}
     * has been called – this helps us verify that the method is invoked exactly once.
     */
    private static class UpperCaseCompositeConverter extends CompositeConverter<String> {
        int transformInvocationCount = 0;

        @Override
        protected String transform(String event, String in) {
            transformInvocationCount++;
            // Defensive: treat {@code null} as empty string.
            return (in == null) ? null : in.toUpperCase();
        }
    }

    /**
     * A minimal concrete {@link FormattingConverter} that simply returns the event
     * unchanged.  Because {@link FormattingConverter#write(StringBuilder, Object)} is
     * final, using this class guarantees that the {@code write} logic exercised by
     * {@link CompositeConverter#convert(Object)} works as expected.
     */
    private static class EchoConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Another concrete {@link FormattingConverter} that appends a constant suffix.
     */
    private static class SuffixConverter extends FormattingConverter<String> {
        private final String suffix;

        SuffixConverter(String suffix) {
            this.suffix = suffix;
        }

        @Override
        public String convert(String event) {
            return event + suffix;
        }
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testConvertWithSingleChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String result = converter.convert("hello");
        assertEquals("HELLO", result);
        assertEquals(1, converter.transformInvocationCount);
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testConvertWithChainOfChildren() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        // first child writes the original event
        EchoConverter first = new EchoConverter();

        // second child appends a suffix
        SuffixConverter second = new SuffixConverter("-world");

        // Build the chain: first -> second
        first.setNext(second);

        converter.setChildConverter(first);

        // Expected intermediate string: "hello-world"
        // After transformation (upper‑casing): "HELLO-WORLD"
        String result = converter.convert("hello");
        assertEquals("HELLO-WORLD", result);
        assertEquals(1, converter.transformInvocationCount);
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testConvertWhenNoChildIsSet() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        // No child converter – the buffer stays empty, thus the intermediate string is ""
        String result = converter.convert("any-event");
        assertEquals("", result);
        assertEquals(1, converter.transformInvocationCount);
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testGetSetChildConverter() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        EchoConverter child = new EchoConverter();

        // initially null
        assertNull(converter.getChildConverter());

        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());

        // replace with another child
        SuffixConverter other = new SuffixConverter("-x");
        converter.setChildConverter(other);
        assertSame(other, converter.getChildConverter());
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testToStringIncludesFormattingInfoAndChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        // Prepare a non‑null FormattingInfo (the concrete class has a sensible toString)
        FormatInfo fmtInfo = new FormatInfo();
        fmtInfo.setMinLength(5);
        fmtInfo.setMaxLength(10);
        fmtInfo.setLeftPad(false);
        converter.setFormattingInfo(fmtInfo);

        // Set a child so that its toString() appears in the output
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String representation = converter.toString();

        // The representation must start with the class name
        assertTrue(representation.startsWith("CompositeConverter<"));

        // It must contain the formatting info (the exact format is not specified, so we check a fragment)
        assertThat(representation, Matchers.containsString(fmtInfo.toString()));

        // It must contain the child's class name
        assertThat(representation, Matchers.containsString(child.getClass().getSimpleName()));

        // It must end with a closing angle bracket
        assertTrue(representation.endsWith(">"));
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void testTransformIsInvokedExactlyOncePerConvert() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        // First conversion
        converter.convert("first");
        assertEquals(1, converter.transformInvocationCount);

        // Second conversion
        converter.convert("second");
        assertEquals(2, converter.transformInvocationCount);
    }
}

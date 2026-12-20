package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link CompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional behaviour of each public method</li>
 *   <li>Edge‑case handling such as a {@code null} child converter and
 *       multiple chained children</li>
 *   <li>Correct {@code toString()} representation with and without
 *       {@link FormattingConverter#getFormattingInfo()}</li>
 * </ul>
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that appends a predefined string
     * to the provided {@link StringBuilder}.  It also implements
     * {@link Converter#convert(Object)} for completeness.
     */
    private static class SimpleStringConverter extends Converter<String> {
        private final String payload;

        SimpleStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            return payload;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(payload);
        }
    }

    /**
     * Concrete {@link CompositeConverter} that records the parameters
     * passed to {@code transform} and returns a deterministic result.
     */
    private static class RecordingCompositeConverter extends CompositeConverter<String> {
        String lastEvent;
        String lastInput;

        @Override
        protected String transform(String event, String in) {
            this.lastEvent = event;
            this.lastInput = in;
            // simple deterministic transformation
            return "[" + in + "]";
        }
    }

    /**
     * Concrete {@link CompositeConverter} that simply upper‑cases the
     * intermediate string – useful to verify that the transformation
     * is applied after all child converters have written to the buffer.
     */
    private static class UpperCaseCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            return in.toUpperCase();
        }
    }

    // -----------------------------------------------------------------
    //  Public method signatures of CompositeConverter<E>
    // -----------------------------------------------------------------
    //  public String convert(E event)
    //  public Converter<E> getChildConverter()
    //  public void setChildConverter(Converter<E> child)
    //  public String toString()
    // -----------------------------------------------------------------

    // ----------------------- basic tests ----------------------------

    @Test
    public void testSetAndGetChildConverter() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("test");
        converter.setChildConverter(child);
        assertSame("Getter should return the same instance set via setter",
                   child, converter.getChildConverter());
    }

    @Test
    public void testConvertWithSingleChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert("ignored-event");
        // child writes "hello", transform upper‑cases it
        assertEquals("HELLO", result);
    }

    @Test
    public void testConvertWithNoChild() {
        // When childConverter is null the buffer stays empty.
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        String result = converter.convert("event");
        // empty string upper‑cased is still empty
        assertEquals("", result);
    }

    @Test
    public void testConvertWithMultipleChainedChildren() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        SimpleStringConverter child1 = new SimpleStringConverter("a");
        SimpleStringConverter child2 = new SimpleStringConverter("b");
        SimpleStringConverter child3 = new SimpleStringConverter("c");

        // chain: child1 -> child2 -> child3
        child1.setNext(child2);
        child2.setNext(child3);

        converter.setChildConverter(child1);
        String result = converter.convert("event");

        // Expected buffer: "abc" -> upper‑cased "ABC"
        assertEquals("ABC", result);
    }

    @Test
    public void testConvertRecordsParametersInTransform() {
        RecordingCompositeConverter converter = new RecordingCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("data");
        converter.setChildConverter(child);

        String output = converter.convert("myEvent");

        // Verify that transform saw the correct parameters
        assertEquals("myEvent", converter.lastEvent);
        assertEquals("data", converter.lastInput);
        // Verify that the returned value matches the transform implementation
        assertEquals("[data]", output);
    }

    @Test
    public void testToStringWithoutFormattingInfoAndWithoutChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        String s = converter.toString();

        assertThat(s, startsWith("CompositeConverter<"));
        assertThat(s, not(containsString("children:")));
        assertThat(s, endsWith(">"));
    }

    @Test
    public void testToStringWithFormattingInfo() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        // FormattingInfo has a public no‑arg constructor in the library.
        FormatInfo fmt = new FormatInfo();
        converter.setFormattingInfo(fmt);

        String s = converter.toString();

        assertThat(s, containsString(fmt.toString()));
    }

    @Test
    public void testToStringWithChildConverter() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("x");
        converter.setChildConverter(child);

        String s = converter.toString();

        assertThat(s, containsString("children:"));
        assertThat(s, containsString(child.toString()));
    }

    // ------------------- edge‑case / defensive tests --------------

    @Test
    public void testSetChildConverterAcceptsNull() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        converter.setChildConverter(null);
        assertNull("Getter should return null after setting null child", converter.getChildConverter());

        // convert should still work (return empty string)
        assertEquals("", converter.convert("any"));
    }

    @Test
    public void testConvertWithNullEvent() {
        // The implementation does not dereference the event, so null is allowed.
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("nullEvent");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        assertEquals("NULLEVENT".toUpperCase(), result);
    }

    @Test
    public void testConvertWhenChildWriteThrowsRuntimeException() {
        // Create a child whose write method deliberately throws.
        Converter<String> explodingChild = new Converter<String>() {
            @Override
            public String convert(String event) { return null; }

            @Override
            public void write(StringBuilder buf, String event) {
                throw new IllegalStateException("boom");
            }
        };

        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        converter.setChildConverter(explodingChild);

        try {
            converter.convert("event");
            fail("Expected IllegalStateException to propagate");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    // ------------------- inheritance sanity checks -----------------

    @Test
    public void testInheritedFormattingInfoIsInitiallyNull() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        assertNull("FormattingInfo should be null by default", converter.getFormattingInfo());
    }

    @Test
    public void testLifecycleMethodsInheritedFromDynamicConverter() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        // start/stop/isStarted are defined in DynamicConverter -> LifeCycle
        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testOptionListHandlingInherited() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        converter.setOptionList(opts);

        assertEquals("opt1", converter.getFirstOption());
        assertSame(opts, converter.getOptionList());
    }
}

package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link IdentityCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>the {@code transform} method (identity behaviour)</li>
 *   <li>delegation to a child {@link Converter} via {@code convert}</li>
 *   <li>getter / setter for the child converter</li>
 *   <li>lifecycle methods inherited from {@link DynamicConverter}</li>
 *   <li>option‑list handling inherited from {@link DynamicConverter}</li>
 *   <li>the {@code toString} implementation</li>
 * </ul>
 *
 * No external mocking frameworks are used; concrete helper classes are defined
 * inside the test file to act as child converters.
 */
public class IdentityCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a predefined string.
     */
    private static class DummyStringConverter extends Converter<String> {
        private final String result;

        DummyStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            // ignore the event, just return the predefined result
            return result;
        }
    }

    /**
     * Subclass exposing the protected {@code transform} method for direct testing.
     */
    private static class ExposedIdentityCompositeConverter extends IdentityCompositeConverter<String> {
        @Override
        public String transform(String event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransformReturnsInputUnchanged() {
        ExposedIdentityCompositeConverter converter = new ExposedIdentityCompositeConverter();

        // normal string
        assertEquals("hello", converter.transform("event", "hello"));

        // empty string
        assertEquals("", converter.transform("event", ""));

        // null input – the contract of CompositeConverter permits null, so we expect null back
        assertNull(converter.transform("event", null));
    }

    @Test
    public void testConvertUsesChildConverterAndIdentityTransform() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // child that returns a known value
        DummyStringConverter child = new DummyStringConverter("child-output");
        converter.setChildConverter(child);

        // convert should delegate to child and then return the same value (identity)
        String result = converter.convert("any-event");
        assertEquals("child-output", result);
    }

    @Test
    public void testConvertReturnsNullWhenChildReturnsNull() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // child that deliberately returns null
        DummyStringConverter child = new DummyStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert("event");
        assertNull(result);
    }

    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        DummyStringConverter child = new DummyStringConverter("x");
        converter.setChildConverter(child);

        Converter<String> retrieved = converter.getChildConverter();
        assertSame("The retrieved child converter should be the same instance that was set",
                child, retrieved);
    }

    @Test
    public void testLifecycleStartStop() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // start and verify state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify state
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        // getFirstOption should return the first element
        assertEquals("firstOption", converter.getFirstOption());

        // verify the internal list is the same reference (defensive copy is not guaranteed)
        assertSame(options, converter.getOptionList());
    }

    @Test
    public void testToStringContainsClassName() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        String description = converter.toString();
        assertNotNull("toString should not return null", description);
        assertThat("toString should contain the simple class name",
                description, Matchers.containsString("IdentityCompositeConverter"));
    }
}

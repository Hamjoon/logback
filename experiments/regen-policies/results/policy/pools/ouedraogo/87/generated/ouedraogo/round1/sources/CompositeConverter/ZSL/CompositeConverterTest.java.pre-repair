package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompositeConverterTest {

    /**
     * A tiny concrete implementation of {@link CompositeConverter} that simply
     * returns the intermediate string unchanged.
     */
    private static class IdentityCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // No transformation – just return what the child converters produced.
            return in;
        }
    }

    /**
     * Simple concrete {@link Converter} that always returns a predefined
     * string when {@link #convert(Object)} is invoked.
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
    }

    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("child");
        converter.setChildConverter(child);
        assertSame("The getter should return the same instance that was set", child, converter.getChildConverter());
    }

    @Test
    public void testConvertWithNoChildReturnsEmptyString() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();
        // No child converter is set – the buffer stays empty.
        String result = converter.convert("any-event");
        assertEquals("When there is no child converter the result should be an empty string", "", result);
    }

    @Test
    public void testConvertWithSingleChild() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert("event");
        assertEquals("The result should be exactly what the single child converter returns", "hello", result);
    }

    @Test
    public void testConvertWithChainOfChildren() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();

        SimpleStringConverter first = new SimpleStringConverter("A");
        SimpleStringConverter second = new SimpleStringConverter("B");
        SimpleStringConverter third = new SimpleStringConverter("C");

        // Build the chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        converter.setChildConverter(first);

        String result = converter.convert("event");
        assertEquals("The intermediate string should be the concatenation of all children", "ABC", result);
    }

    @Test
    public void testToStringWithoutFormattingInfoOrChildren() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();

        String description = converter.toString();

        assertThat("toString should start with the class name and opening bracket",
                description, startsWith("CompositeConverter<"));
        assertThat("toString should end with a closing bracket", description, endsWith(">"));
        assertThat("When no child is present, the string should not contain 'children:'",
                description, not(containsString("children:")));
    }

    @Test
    public void testToStringWithFormattingInfoAndChild() {
        IdentityCompositeConverter converter = new IdentityCompositeConverter();

        // Create a dummy FormatInfo – the concrete class in Logback has a default ctor.
        FormatInfo fmtInfo = new FormatInfo();
        converter.setFormattingInfo(fmtInfo);

        SimpleStringConverter child = new SimpleStringConverter("x");
        converter.setChildConverter(child);

        String description = converter.toString();

        assertThat(description, containsString(fmtInfo.toString()));
        assertThat(description, containsString("children:"));
        assertThat(description, containsString(child.toString()));
    }
}

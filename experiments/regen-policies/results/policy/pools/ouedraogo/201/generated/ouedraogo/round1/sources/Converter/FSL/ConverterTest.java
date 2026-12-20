package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link Converter}.
 *
 * The abstract class itself cannot be instantiated, therefore a minimal concrete
 * implementation is provided as a private static inner class.  The tests cover:
 *
 * <ul>
 *   <li>the default behaviour of {@code write}</li>
 *   <li>the {@code getNext} / {@code setNext} contract, including the
 *       {@code IllegalStateException} when attempting to set the next converter
 *       more than once.</li>
 *   <li>handling of {@code null} events by the concrete implementation.</li>
 * </ul>
 */
public class ConverterTest {

    /**
     * Simple concrete implementation of {@link Converter} that works with {@link String}
     * events.  The {@code convert} method returns the event itself, or the literal
     * string {@code "null"} when the supplied event is {@code null}.
     */
    private static class StringIdentityConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event != null ? event : "null";
        }
    }

    @Test
    public void write_AppendsConvertedValue_ToStringBuilder() {
        Converter<String> converter = new StringIdentityConverter();
        StringBuilder sb = new StringBuilder("prefix-");

        converter.write(sb, "value");

        assertEquals("prefix-value", sb.toString());
    }

    @Test
    public void write_AppendsLiteralNull_WhenEventIsNull() {
        Converter<String> converter = new StringIdentityConverter();
        StringBuilder sb = new StringBuilder();

        converter.write(sb, null);

        assertEquals("null", sb.toString());
    }

    @Test
    public void getNext_ReturnsNull_ByDefault() {
        Converter<String> converter = new StringIdentityConverter();
        assertNull("Next converter should be null before it is set", converter.getNext());
    }

    @Test
    public void setNext_StoresReference_And_getNextReturnsIt() {
        Converter<String> first = new StringIdentityConverter();
        Converter<String> second = new StringIdentityConverter();

        first.setNext(second);

        assertSame("getNext should return the exact instance that was set", second, first.getNext());
    }

    @Test(expected = IllegalStateException.class)
    public void setNext_ThrowsWhenCalledTwice() {
        Converter<String> first = new StringIdentityConverter();
        Converter<String> second = new StringIdentityConverter();
        Converter<String> third = new StringIdentityConverter();

        first.setNext(second);
        // The second call must fail
        first.setNext(third);
    }

    @Test
    public void setNext_AllowsNullAssignment() {
        Converter<String> converter = new StringIdentityConverter();

        // Setting a null next converter is legal because the field type is a reference.
        converter.setNext(null);

        assertNull("After setting null, getNext should return null", converter.getNext());
    }

    @Test
    public void write_DoesNotInteractWithNextConverter() {
        // This test ensures that the default implementation of write does *not*
        // automatically invoke the next converter – a behaviour that concrete
        // subclasses may decide to implement themselves.
        StringIdentityConverter first = new StringIdentityConverter();
        StringIdentityConverter second = new StringIdentityConverter();

        first.setNext(second);
        StringBuilder sb = new StringBuilder();

        first.write(sb, "first");

        // Only the first converter's output should be present.
        assertEquals("first", sb.toString());
    }
}

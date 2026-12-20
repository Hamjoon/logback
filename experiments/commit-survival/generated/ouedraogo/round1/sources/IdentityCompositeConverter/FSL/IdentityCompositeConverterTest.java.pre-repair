package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link IdentityCompositeConverter}.
 *
 * The class under test simply returns the string it receives from its child
 * converter unchanged.  The tests therefore concentrate on the interaction
 * between {@code convert(..)} (implemented in the abstract base class) and the
 * overridden {@code transform(..)} method.
 *
 * No external Logback classes are instantiated – only the public API that is
 * available in the supplied source code is used.
 */
public class IdentityCompositeConverterTest {

    /**
     * A tiny concrete {@link Converter} that writes a predefined literal
     * to the supplied {@link StringBuilder}.  The {@code convert(..)} method
     * is also overridden for completeness, but the {@code write(..)} method
     * is what {@code CompositeConverter.convert(..)} uses.
     */
    private static class LiteralConverter<E> extends Converter<E> {
        private final String literal;

        LiteralConverter(String literal) {
            this.literal = literal;
        }

        @Override
        public String convert(E event) {
            return literal;
        }

        @Override
        public void write(StringBuilder buf, E event) {
            if (literal != null) {
                buf.append(literal);
            }
        }
    }

    /**
     * Exposes the protected {@code transform(..)} method so that it can be
     * called directly from the test code.
     */
    private static class TestableIdentityCompositeConverter<E> extends IdentityCompositeConverter<E> {
        public String invokeTransform(E event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransformReturnsInputUnchanged() {
        TestableIdentityCompositeConverter<Object> icc = new TestableIdentityCompositeConverter<>();

        // normal non‑null string
        assertEquals("abc", icc.invokeTransform(new Object(), "abc"));

        // empty string
        assertEquals("", icc.invokeTransform(new Object(), ""));

        // null input – the method must simply return null
        assertNull(icc.invokeTransform(new Object(), null));
    }

    @Test
    public void testConvertDelegatesToChildAndReturnsItsOutput() {
        IdentityCompositeConverter<Object> icc = new IdentityCompositeConverter<>();

        // child that writes the literal "hello"
        LiteralConverter<Object> child = new LiteralConverter<>("hello");
        icc.setChildConverter(child);

        // the event object is irrelevant for this converter
        Object dummyEvent = new Object();

        String result = icc.convert(dummyEvent);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertWithEmptyChildOutput() {
        IdentityCompositeConverter<Object> icc = new IdentityCompositeConverter<>();

        // child that writes an empty string
        LiteralConverter<Object> child = new LiteralConverter<>("");
        icc.setChildConverter(child);

        Object dummyEvent = null; // null is acceptable – the converter does not use it
        String result = icc.convert(dummyEvent);

        // According to the typical CompositeConverter implementation an empty
        // output is returned as an empty string (not null).
        assertEquals("", result);
    }

    @Test
    public void testConvertWithoutChildReturnsNull() {
        IdentityCompositeConverter<Object> icc = new IdentityCompositeConverter<>();

        // No child converter is set – the base class should pass a null
        // value to {@code transform}, which in turn returns null.
        Object dummyEvent = new Object();
        String result = icc.convert(dummyEvent);
        assertNull(result);
    }

    @Test
    public void testConvertWithChildThatWritesNothing() {
        IdentityCompositeConverter<Object> icc = new IdentityCompositeConverter<>();

        // child whose write method does nothing (produces no characters)
        Converter<Object> silentChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }

            @Override
            public void write(StringBuilder buf, Object event) {
                // deliberately empty – nothing appended to the buffer
            }
        };
        icc.setChildConverter(silentChild);

        String result = icc.convert(new Object());

        // The base class receives a null/empty intermediate result;
        // the identity transform returns that value unchanged.
        assertNull(result);
    }
}

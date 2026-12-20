package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link LiteralConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic {@code convert} contract (returns the literal unchanged)</li>
 *   <li>handling of {@code null} and empty literals</li>
 *   <li>behaviour with various input objects, including {@code null}</li>
 *   <li>the {@code write} method inherited from {@link Converter}</li>
 *   <li>the chaining mechanism via {@code setNext}/{@code getNext}</li>
 *   <li>edge cases such as very long literals and Unicode characters</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real instances created
 * via their public constructors.  The generic type parameter {@code E} is
 * exercised with {@code Object} because {@code LiteralConverter} does not
 * depend on the concrete type.
 */
public class LiteralConverterTest {

    /**
     * Helper converter that records the value it receives via {@code write}.
     * Used to verify that {@code LiteralConverter.write} correctly forwards
     * to the next converter in the chain.
     */
    private static final class RecordingConverter extends Converter<Object> {
        private final StringBuilder received = new StringBuilder();

        @Override
        public String convert(Object event) {
            // simply return a marker string; the actual value is irrelevant for the test.
            return "[NEXT]";
        }

        @Override
        public void write(StringBuilder buf, Object event) {
            // Record the buffer content *before* delegating to super (which would
            // call convert and then append the result).  This allows us to see
            // exactly what the previous converter wrote.
            received.append(buf.toString());
            super.write(buf, event);
        }

        public String getReceived() {
            return received.toString();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  BASIC CONVERT TESTS                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertReturnsLiteral_Unchanged() {
        String literal = "static text";
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);
        assertEquals("convert() must return the exact literal supplied at construction",
                literal, lc.convert(new Object()));
    }

    @Test
    public void convertIgnoresInputObject() {
        LiteralConverter<Object> lc = new LiteralConverter<>("ignore-me");
        // Pass a variety of objects, including null, and expect the same result.
        Object[] inputs = {null, "string", 123, new Object(), Boolean.TRUE};
        for (Object input : inputs) {
            assertEquals("convert() must ignore the input event", "ignore-me", lc.convert(input));
        }
    }

    @Test
    public void convertHandlesEmptyLiteral() {
        LiteralConverter<Object> lc = new LiteralConverter<>("");
        assertEquals("Empty literal should be returned unchanged", "", lc.convert(new Object()));
    }

    @Test
    public void convertHandlesNullLiteral() {
        // The class does not guard against null; it should simply return null.
        LiteralConverter<Object> lc = new LiteralConverter<>(null);
        assertNull("Literal set to null should be returned as null", lc.convert(new Object()));
    }

    @Test
    public void convertHandlesUnicodeAndSpecialChars() {
        String unicode = "Ω≈ç√∫˜µ≤≥÷";
        LiteralConverter<Object> lc = new LiteralConverter<>(unicode);
        assertEquals("Unicode literal must be preserved", unicode, lc.convert(new Object()));
    }

    @Test
    public void convertHandlesVeryLongLiteral() {
        // Build a string of 10,000 'a' characters.
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longLiteral = sb.toString();

        LiteralConverter<Object> lc = new LiteralConverter<>(longLiteral);
        assertEquals("Long literals must be returned unchanged", longLiteral, lc.convert(new Object()));
    }

    /* --------------------------------------------------------------------- */
    /*  WRITE METHOD TESTS                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void writeAppendsLiteralToStringBuilder() {
        LiteralConverter<Object> lc = new LiteralConverter<>("hello");
        StringBuilder buf = new StringBuilder("prefix-");
        lc.write(buf, new Object()); // event is ignored
        assertEquals("write() should append the literal after existing content",
                "prefix-hello", buf.toString());
    }

    @Test
    public void writeWorksWithEmptyStringBuilder() {
        LiteralConverter<Object> lc = new LiteralConverter<>("world");
        StringBuilder buf = new StringBuilder();
        lc.write(buf, null);
        assertEquals("write() must correctly handle an empty buffer", "world", buf.toString());
    }

    @Test
    public void writeDoesNotAlterBufferWhenLiteralIsNull() {
        LiteralConverter<Object> lc = new LiteralConverter<>(null);
        StringBuilder buf = new StringBuilder("initial");
        lc.write(buf, new Object());
        // According to Converter.write implementation, a null return from convert()
        // results in no characters being appended.
        assertEquals("Buffer should stay unchanged when literal is null", "initial", buf.toString());
    }

    @Test
    public void writeChainsToNextConverter() {
        // First converter produces "first"
        LiteralConverter<Object> first = new LiteralConverter<>("first");
        // Next converter records what it sees before appending its own output.
        RecordingConverter recorder = new RecordingConverter();

        first.setNext(recorder);
        StringBuilder buf = new StringBuilder();

        // Invoke write on the head of the chain.
        first.write(buf, new Object());

        // After the chain finishes, the buffer should contain "first[NEXT]".
        assertEquals("Chained write should concatenate results of both converters",
                "first[NEXT]", buf.toString());

        // Additionally, the recorder should have seen the buffer *before* its own output.
        // That is, it should have recorded "first".
        assertEquals("Recorder must have observed the buffer state before its own conversion",
                "first", recorder.getReceived());
    }

    @Test
    public void writeHandlesNullNextConverterGracefully() {
        // No next converter – should behave exactly like a single converter.
        LiteralConverter<Object> lc = new LiteralConverter<>("solo");
        StringBuilder buf = new StringBuilder();
        lc.write(buf, null);
        assertEquals("write() without a next converter must still append its literal", "solo", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  NEXT CONVERTER ACCESSORS                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetNextConverter() {
        LiteralConverter<Object> head = new LiteralConverter<>("head");
        LiteralConverter<Object> tail = new LiteralConverter<>("tail");

        head.setNext(tail);
        assertSame("getNext() must return the exact instance passed to setNext()", tail, head.getNext());
    }

    @Test
    public void getNextReturnsNullWhenNotSet() {
        LiteralConverter<Object> lc = new LiteralConverter<>("lonely");
        assertNull("Initially, getNext() should return null", lc.getNext());
    }

    @Test
    public void setNextAcceptsNullToBreakChain() {
        LiteralConverter<Object> head = new LiteralConverter<>("head");
        LiteralConverter<Object> tail = new LiteralConverter<>("tail");
        head.setNext(tail);
        // Break the chain
        head.setNext(null);
        assertNull("After setting null, getNext() must return null", head.getNext());
    }

    /* --------------------------------------------------------------------- */
    /*  CONSTRUCTOR BEHAVIOUR                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorStoresLiteralReference() {
        // Verify that the literal stored is the same reference passed in.
        String literal = new String("reference-test"); // force a distinct object
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);
        // Use reflection to fetch the private field (allowed because the test is in the same package)
        try {
            java.lang.reflect.Field f = LiteralConverter.class.getDeclaredField("literal");
            f.setAccessible(true);
            Object stored = f.get(lc);
            assertSame("Constructor must keep the exact literal reference", literal, stored);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e);
        }
    }
}

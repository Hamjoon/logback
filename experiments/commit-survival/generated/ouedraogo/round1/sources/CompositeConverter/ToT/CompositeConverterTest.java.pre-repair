package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompositeConverter}.
 *
 * The suite is written from the perspective of three “experts”:
 *
 * 1. **Behaviour Expert** – verifies the core conversion logic ( {@code convert} )
 *    including chaining of child converters and the invocation of {@code transform}.
 *
 * 2. **API Expert** – checks the getter / setter contract for the child converter
 *    and the {@code toString} representation (including optional {@code FormatInfo}).
 *
 * 3. **Edge‑Case Expert** – exercises null‑handling, empty chains and a {@code null}
 *    result from {@code transform}.
 *
 * A minimal concrete subclass {@code TestCompositeConverter} is provided inside the
 * test file (the library itself only defines the abstract class).  The subclass
 * implements {@code transform} in a predictable way so that the behaviour of the
 * abstract base can be observed without the need for any external library code.
 *
 * All auxiliary classes ( {@code SimpleConverter} and {@code TestCompositeConverter} )
 * are **real** objects – no mocking frameworks are used and no additional library
 * classes are introduced beyond those listed in the problem statement.
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that writes a predefined string to the buffer.
     */
    private static class SimpleConverter extends Converter<String> {
        private final String payload;

        SimpleConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            // Not used by the tests – required only because the method is abstract.
            return payload;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // The contract of {@code write} is to append something to the buffer.
            buf.append(payload);
        }

        @Override
        public String toString() {
            return "SimpleConverter[" + payload + "]";
        }
    }

    /**
     * Concrete implementation of {@link CompositeConverter} that simply forwards the
     * intermediate string unchanged (Behaviour Expert) or optionally decorates it.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        private final String prefix;
        private final String suffix;
        private final boolean returnNull;

        /**
         * @param prefix      text to prepend in {@code transform}; may be {@code null}
         * @param suffix      text to append in {@code transform}; may be {@code null}
         * @param returnNull  if {@code true} {@code transform} returns {@code null}
         */
        TestCompositeConverter(String prefix, String suffix, boolean returnNull) {
            this.prefix = prefix;
            this.suffix = suffix;
            this.returnNull = returnNull;
        }

        @Override
        protected String transform(String event, String in) {
            if (returnNull) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            if (prefix != null) {
                sb.append(prefix);
            }
            sb.append(in);
            if (suffix != null) {
                sb.append(suffix);
            }
            return sb.toString();
        }

        @Override
        public String toString() {
            // Delegates to the super implementation – useful for the API Expert test.
            return super.toString();
        }
    }

    /*** Behaviour Expert – test basic conversion with a single child ***/
    @Test
    public void testConvert_singleChild_noTransformation() {
        // Arrange
        SimpleConverter child = new SimpleConverter("hello");
        TestCompositeConverter cc = new TestCompositeConverter(null, null, false);
        cc.setChildConverter(child);

        // Act
        String result = cc.convert("ignored-event");

        // Assert
        assertEquals("hello", result);
    }

    /*** Behaviour Expert – test conversion with a chain of two children ***/
    @Test
    public void testConvert_twoChildren_chainedInOrder() {
        // Arrange
        SimpleConverter first = new SimpleConverter("A");
        SimpleConverter second = new SimpleConverter("B");
        // Link the converters
        first.setNext(second);

        TestCompositeConverter cc = new TestCompositeConverter(null, null, false);
        cc.setChildConverter(first);

        // Act
        String result = cc.convert("event");

        // Assert – order must be first then second
        assertEquals("AB", result);
    }

    /*** Behaviour Expert – verify that {@code transform} is applied ***/
    @Test
    public void testConvert_withTransformPrefixSuffix() {
        // Arrange
        SimpleConverter child = new SimpleConverter("core");
        TestCompositeConverter cc = new TestCompositeConverter("<", ">", false);
        cc.setChildConverter(child);

        // Act
        String result = cc.convert("any");

        // Assert – prefix and suffix added around the child's output
        assertEquals("<core>", result);
    }

    /*** API Expert – getter and setter for child converter ***/
    @Test
    public void testGetSetChildConverter() {
        // Arrange
        SimpleConverter child = new SimpleConverter("x");
        TestCompositeConverter cc = new TestCompositeConverter(null, null, false);

        // Act & Assert
        assertNull("Initially childConverter must be null", cc.getChildConverter());

        cc.setChildConverter(child);
        assertSame("Getter must return the same instance set via setter", child, cc.getChildConverter());
    }

    /*** API Expert – toString includes formattingInfo and child description ***/
    @Test
    public void testToString_includesFormattingInfoAndChildren() {
        // Arrange
        SimpleConverter child = new SimpleConverter("payload");
        TestCompositeConverter cc = new TestCompositeConverter(null, null, false);
        cc.setChildConverter(child);

        // The library's FormatInfo class has a default constructor; we use it.
        // The exact string representation of FormatInfo is not defined here,
        // but we can assert that its toString() appears in the composite's toString().
        FormatInfo fmtInfo = new FormatInfo(); // assume default ctor exists
        cc.setFormattingInfo(fmtInfo);

        // Act
        String description = cc.toString();

        // Assert
        assertTrue("toString must contain class name",
                description.startsWith("CompositeConverter<"));
        assertTrue("toString must contain formattingInfo's toString()",
                description.contains(fmtInfo.toString()));
        assertTrue("toString must contain child converter's toString()",
                description.contains(child.toString()));
        assertTrue("toString must end with '>'", description.endsWith(">"));
    }

    /*** Edge‑Case Expert – null child converter results in empty intermediate string ***/
    @Test
    public void testConvert_nullChild_returnsEmptyOrTransformed() {
        // Arrange
        TestCompositeConverter cc = new TestCompositeConverter("pre-", "-post", false);
        // No childConverter set → remains null

        // Act
        String result = cc.convert("event");

        // Assert – transform receives empty string, so result should be "pre--post"
        assertEquals("pre--post", result);
    }

    /*** Edge‑Case Expert – transform returning null propagates null ***/
    @Test
    public void testConvert_transformReturnsNull_resultsInNull() {
        // Arrange
        SimpleConverter child = new SimpleConverter("data");
        TestCompositeConverter cc = new TestCompositeConverter(null, null, true); // returnNull = true
        cc.setChildConverter(child);

        // Act
        String result = cc.convert("event");

        // Assert
        assertNull("When transform returns null, convert must return null", result);
    }

    /*** Edge‑Case Expert – child chain with a null next element ***/
    @Test
    public void testConvert_childWithNullNext_ignoresNull() {
        // Arrange
        SimpleConverter only = new SimpleConverter("solo");
        // Do NOT set a next converter → getNext() will be null

        TestCompositeConverter cc = new TestCompositeConverter(null, null, false);
        cc.setChildConverter(only);

        // Act
        String result = cc.convert("ignored");

        // Assert
        assertEquals("solo", result);
    }
}

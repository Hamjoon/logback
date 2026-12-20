package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class CompositeConverterTest {

    /* -------------------------------------------------------------
     * Helper concrete implementations used by the tests
     * ----------------------------------------------------------- */

    /** Concrete CompositeConverter that delegates its transformation to a
     *  BiFunction so that each test can decide what the transform step does. */
    private static class TestComposite extends CompositeConverter<String> {
        private final BiFunction<String, String, String> transformer;

        TestComposite(BiFunction<String, String, String> transformer) {
            this.transformer = transformer;
        }

        @Override
        protected String transform(String event, String in) {
            return transformer.apply(event, in);
        }
    }

    /** Simple leaf converter that always writes a fixed string. */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(String event) {
            return fixed;
        }
    }

    /** Converter that throws a RuntimeException when its convert method is called. */
    private static class ExceptionThrowingConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            throw new IllegalStateException("boom");
        }
    }

    /* -------------------------------------------------------------
     * 1. Tests for setChildConverter / getChildConverter
     * ----------------------------------------------------------- */

    @Test
    public void testSetAndGetChildConverter_nonNull() {
        TestComposite cc = new TestComposite((e, i) -> i);
        FixedStringConverter child = new FixedStringConverter("child");
        cc.setChildConverter(child);
        assertSame("Getter should return the exact instance set via setter", child, cc.getChildConverter());
    }

    @Test
    public void testSetChildConverter_null() {
        TestComposite cc = new TestComposite((e, i) -> i);
        cc.setChildConverter(null);
        assertNull("Getter must return null after setting null", cc.getChildConverter());
    }

    /* -------------------------------------------------------------
     * 2. Tests for convert()
     * ----------------------------------------------------------- */

    @Test
    public void testConvert_singleChild() {
        // transformer just returns the intermediate string unchanged
        TestComposite cc = new TestComposite((event, in) -> in);
        FixedStringConverter child = new FixedStringConverter("ABC");
        cc.setChildConverter(child);

        String result = cc.convert("ignoredEvent");
        assertEquals("ABC", result);
    }

    @Test
    public void testConvert_noChild_returnsEmptyStringFromTransform() {
        // transform will prepend "X:" to whatever it receives
        TestComposite cc = new TestComposite((event, in) -> "X:" + in);
        cc.setChildConverter(null); // explicit, though default is null

        String result = cc.convert("any");
        assertEquals("X:", result); // because intermediate string is empty
    }

    @Test
    public void testConvert_multipleChildren_chainOrder() {
        // First child writes "A", second child writes "B"
        FixedStringConverter first = new FixedStringConverter("A");
        FixedStringConverter second = new FixedStringConverter("B");
        first.setNext(second); // link the chain

        // transform just returns the intermediate string unchanged
        TestComposite cc = new TestComposite((event, in) -> in);
        cc.setChildConverter(first);

        String result = cc.convert("event");
        assertEquals("AB", result);
    }

    @Test(expected = IllegalStateException.class)
    public void testConvert_childThrowsException_propagates() {
        TestComposite cc = new TestComposite((event, in) -> in);
        cc.setChildConverter(new ExceptionThrowingConverter());

        // The exception should bubble up – the test passes if it is thrown.
        cc.convert("event");
    }

    @Test
    public void testConvert_transformReturnsNull_resultIsNull() {
        TestComposite cc = new TestComposite((event, in) -> null);
        FixedStringConverter child = new FixedStringConverter("data");
        cc.setChildConverter(child);

        assertNull("When transform returns null, convert must return null", cc.convert("event"));
    }

    /* -------------------------------------------------------------
     * 3. Tests for toString()
     * ----------------------------------------------------------- */

    @Test
    public void testToString_withoutFormattingInfo_andWithoutChild() {
        TestComposite cc = new TestComposite((e, i) -> i);
        // No formattingInfo set, no child
        String s = cc.toString();

        assertTrue("String must contain class name", s.contains("CompositeConverter<"));
        assertTrue("String must end with '>'", s.endsWith(">"));
        assertFalse("Should not contain 'children' when no child is set", s.contains("children"));
    }

    @Test
    public void testToString_withFormattingInfo_andChild() {
        TestComposite cc = new TestComposite((e, i) -> i);
        // Set a dummy formattingInfo
        FormatInfo fmt = new FormatInfo();
        fmt.setMinLength(5);
        fmt.setMaxLength(10);
        fmt.setLeftPad(true);
        cc.setFormattingInfo(fmt);

        FixedStringConverter child = new FixedStringConverter("X");
        cc.setChildConverter(child);

        String s = cc.toString();

        assertTrue("String must contain the formattingInfo representation", s.contains(fmt.toString()));
        assertTrue("String must contain the child description", s.contains(child.toString()));
        assertTrue("String must contain ', children: ' separator", s.contains(", children: "));
    }

    /* -------------------------------------------------------------
     * 4. Simple sanity checks for inherited lifecycle methods
     * ----------------------------------------------------------- */

    @Test
    public void testLifecycle_startStop_isStarted() {
        TestComposite cc = new TestComposite((e, i) -> i);
        // CompositeConverter inherits LifeCycle from DynamicConverter
        assertFalse("Initially not started", cc.isStarted());

        cc.start();
        assertTrue("After start() should be started", cc.isStarted());

        cc.stop();
        assertFalse("After stop() should not be started", cc.isStarted());
    }
}

package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link GrayCompositeConverter}.
 *
 * The tests focus on the concrete behaviour provided by
 * {@link GrayCompositeConverter} together with the logic inherited from
 * {@link ForegroundCompositeConverterBase}.  The important contract is that
 * the converter wraps the output of its child converter with the ANSI codes
 * for **bold black** (gray) and then resets the colour.
 *
 * The ANSI constants are defined in {@link ANSIConstants}:
 * <ul>
 *   <li>{@code BOLD}</li>
 *   <li>{@code BLACK_FG}</li>
 *   <li>{@code DEFAULT}</li>
 * </ul>
 *
 * The expected output format is:
 *
 * <pre>
 *   BOLD + BLACK_FG + &lt;child-output&gt; + DEFAULT
 * </pre>
 *
 * The tests use a tiny concrete {@link Converter} implementation that simply
 * returns a predefined string.  No mocking frameworks are used – the test
 * creates real objects only from the public API that is visible in the
 * supplied source.
 */
public class GrayCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns the string
     * supplied at construction time.  It deliberately ignores the event
     * argument – the converter under test does not depend on the event
     * content for colour calculation.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    /**
     * Subclass of {@link GrayCompositeConverter} that exposes the protected
     * {@code transform} method for direct testing.
     */
    private static class ExposedGrayCompositeConverter extends GrayCompositeConverter<Object> {
        String exposeTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testGetForegroundColorCode_isBoldBlack() throws Exception {
        // The method is protected; we access it via reflection.
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        java.lang.reflect.Method method = GrayCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, new Object());

        // Expected code is BOLD + BLACK_FG (as defined in ANSIConstants)
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLACK_FG, code);
    }

    @Test
    public void testTransformWrapsInputWithAnsiCodes() {
        ExposedGrayCompositeConverter converter = new ExposedGrayCompositeConverter();

        // The expected prefix and suffix according to the contract.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        String input = "payload";
        String result = converter.exposeTransform(new Object(), input);

        assertEquals(expectedPrefix + input + expectedSuffix, result);
    }

    @Test
    public void testConvertDelegatesToChildAndWrapsResult() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // Child converter that returns a fixed string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);

        // Start the converter hierarchy – required by the Logback contract.
        converter.start();

        // The expected full coloured output.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG
                + "child-output" + ANSIConstants.DEFAULT;

        String actual = converter.convert(new Object());
        assertEquals(expected, actual);
    }

    @Test
    public void testConvertWithNullChildReturnsNull() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // No child converter is set – this mimics a mis‑configured pattern.
        converter.start();

        // According to the base implementation, when there is no child the
        // conversion result should be null (the same behaviour as the parent
        // class when getChildConverter() returns null).
        assertNull(converter.convert(new Object()));
    }

    @Test
    public void testConvertWithEmptyStringChild() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("");
        converter.setChildConverter(child);
        converter.start();

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG
                + "" + ANSIConstants.DEFAULT;
        assertEquals(expected, converter.convert(new Object()));
    }

    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        String s = converter.toString();
        assertNotNull(s);
        // The default implementation of toString() in the hierarchy includes the
        // simple class name; we only verify that the name is present.
        assertTrue(s.contains(GrayCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void testLifecycleMethods() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testOptionHandlingDoesNotAffectColouring() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // Provide an arbitrary option list – the gray converter does not use it.
        java.util.List<String> options = java.util.Collections.singletonList("unused");
        converter.setOptionList(options);
        assertEquals("unused", converter.getFirstOption());

        // Ensure normal colour wrapping still works.
        FixedStringConverter child = new FixedStringConverter("opt");
        converter.setChildConverter(child);
        converter.start();

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG
                + "opt" + ANSIConstants.DEFAULT;
        assertEquals(expected, converter.convert(new Object()));
    }
}

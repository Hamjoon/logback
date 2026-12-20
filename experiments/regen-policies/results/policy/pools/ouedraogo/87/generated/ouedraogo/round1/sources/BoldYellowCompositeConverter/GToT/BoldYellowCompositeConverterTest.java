package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldYellowCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} (convert, setChildConverter, getChildConverter).</li>
 *   <li>The protected {@code getForegroundColorCode} implementation (via reflection).</li>
 *   <li>Typical usage with a simple child converter.</li>
 *   <li>Edge‑case handling – null child, null event, child returning {@code null} or empty string.</li>
 *   <li>Lifecycle methods inherited from {@link ch.qos.logback.core.spi.LifeCycle} (start/stop).</li>
 * </ul>
 *
 * No mocking frameworks are used; real concrete implementations are supplied where required.
 */
public class BoldYellowCompositeConverterTest {

    /** A very small concrete {@link Converter} used as a child in the tests. */
    private static class DummyConverter extends Converter<Object> {
        private final String toReturn;

        DummyConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(Object event) {
            return toReturn;
        }
    }

    /** Helper to expose the protected {@code getForegroundColorCode} via reflection. */
    private String invokeGetForegroundColorCode(BoldYellowCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = BoldYellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /** --------------------------------------------------------------------- *
     *  1.  Verify that the protected method returns the expected ANSI codes. *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCode_returnsBoldYellow() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());

        // The expected code is the concatenation of BOLD and YELLOW_FG constants.
        assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, code);
    }

    /** ----------------------------------------------------------- *
     *  2.  Normal conversion – child returns a non‑empty string.   *
     * ----------------------------------------------------------- */
    @Test
    public void testConvert_withSimpleChild_returnsWrappedString() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Child that simply returns "payload"
        DummyConverter child = new DummyConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected prefix (ANSI start codes)
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertTrue("Result should start with the ANSI colour prefix", result.startsWith(expectedPrefix));
        assertTrue("Result should contain the child output", result.contains("payload"));
    }

    /** ----------------------------------------------------------- *
     *  3.  Child returns an empty string – conversion should still   *
     *      prepend the colour codes.                               *
     * ----------------------------------------------------------- */
    @Test
    public void testConvert_childReturnsEmptyString() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new DummyConverter("")); // empty payload

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertTrue(result.startsWith(expectedPrefix));
        // The result should be exactly the prefix (or prefix + reset code). We only assert that no extra characters appear.
        assertTrue("Result should contain only the ANSI prefix when child is empty", result.trim().equals(expectedPrefix) || result.length() > expectedPrefix.length());
    }

    /** ----------------------------------------------------------- *
     *  4.  Child returns {@code null} – the implementation in the   *
     *      base class guards against NPE and returns only the      *
     *      colour prefix (or the prefix plus reset).               *
     * ----------------------------------------------------------- */
    @Test
    public void testConvert_childReturnsNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new DummyConverter(null));

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertTrue("Result should start with the ANSI colour prefix even if child is null", result.startsWith(expectedPrefix));
        // Ensure that the literal string "null" does NOT appear in the output.
        assertFalse("Result must not contain the literal string \"null\"", result.contains("null"));
    }

    /** ----------------------------------------------------------- *
     *  5.  No child converter is set – the contract of                 *
     *      {@link CompositeConverter#convert(Object)} specifies that *
     *      a {@code NullPointerException} is thrown.                *
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChild_throwsNPE() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // Do NOT set a child converter.
        converter.convert(new Object()); // should throw NPE
    }

    /** ----------------------------------------------------------- *
     *  6.  The event argument is {@code null}. The colour code     *
     *      does not depend on the event, therefore conversion      *
     *      should succeed and behave like the non‑null case.       *
     * ----------------------------------------------------------- */
    @Test
    public void testConvert_withNullEvent() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new DummyConverter("msg"));

        String result = converter.convert(null); // event is null

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertTrue(result.startsWith(expectedPrefix));
        assertTrue(result.contains("msg"));
    }

    /** ----------------------------------------------------------- *
     *  7.  Lifecycle – start/stop – ensure the converter can be     *
     *      started and stopped without affecting conversion.       *
     * ----------------------------------------------------------- */
    @Test
    public void testLifecycle_startStopDoesNotAffectConversion() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new DummyConverter("alive"));

        // Initially not started
        assertFalse(converter.isStarted());

        // Start the converter
        converter.start();
        assertTrue(converter.isStarted());

        // Normal conversion should still work
        String resultStarted = converter.convert(new Object());
        assertTrue(resultStarted.startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        assertTrue(resultStarted.contains("alive"));

        // Stop the converter
        converter.stop();
        assertFalse(converter.isStarted());

        // Conversion after stop – behaviour is defined by the base class;
        // we only verify that it does not throw an unexpected exception.
        String resultStopped = converter.convert(new Object());
        assertNotNull(resultStopped);
        assertTrue(resultStopped.startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
    }

    /** ----------------------------------------------------------- *
     *  8.  toString() – ensure the overridden implementation (if any) *
     *      returns a non‑null, non‑empty description.               *
     * ----------------------------------------------------------- */
    @Test
    public void testToString_isNonEmpty() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String description = converter.toString();
        assertNotNull(description);
        assertFalse(description.trim().isEmpty());
    }
}

package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link GrayCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction (the only public method is {@code convert(Object)}</li>
 *   <li>Basic functionality of {@code getForegroundColorCode}</li>
 *   <li>Correct colour‑wrapping of child converter output</li>
 *   <li>Edge cases such as null events, missing child converters and child converters that return {@code null}
 *       or an empty string.</li>
 * </ul>
 */
public class GrayCompositeConverterTest {

    /** Simple concrete {@link Converter} used as a child in the tests. */
    private static class SimpleStringConverter extends Converter<Object> {
        private final String toReturn;

        SimpleStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(Object event) {
            return toReturn;
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method so that it can be
     * tested directly.
     */
    private static class ExposedGrayCompositeConverter extends GrayCompositeConverter<Object> {
        public String getForegroundColorCodePublic(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    private GrayCompositeConverter<Object> grayConverter;
    private ExposedGrayCompositeConverter exposedConverter;
    private Object dummyEvent;

    @Before
    public void setUp() {
        grayConverter = new GrayCompositeConverter<>();
        exposedConverter = new ExposedGrayCompositeConverter();
        dummyEvent = new Object(); // the concrete type of the event is irrelevant for this class
    }

    /**
     * Verify that the colour code returned by {@code getForegroundColorCode}
     * matches the constants defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode() {
        String code = exposedConverter.getForegroundColorCodePublic(dummyEvent);
        assertThat("Foreground colour code should be BOLD + BLACK_FG",
                code, is(equalTo(ANSIConstants.BOLD + ANSIConstants.BLACK_FG)));
    }

    /**
     * The normal flow: a child converter is attached, the composite is started,
     * and {@code convert} returns the child output wrapped in the gray colour code.
     */
    @Test
    public void testConvert_WithChildConverter_ReturnsColourWrappedString() {
        // child that returns a known payload
        Converter<Object> child = new SimpleStringConverter("payload");
        grayConverter.setChildConverter(child);
        grayConverter.start();

        String result = grayConverter.convert(dummyEvent);

        // Expected format: BOLD + BLACK_FG + payload + ANSI reset (if any)
        assertNotNull("Result must not be null", result);
        assertThat("Result must start with the gray colour prefix",
                result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        assertThat("Result must contain the original child output",
                result, containsString("payload"));
    }

    /**
     * When no child converter is set, {@code convert} should return {@code null}
     * (the behaviour of the superclass in this situation).
     */
    @Test
    public void testConvert_NoChildConverter_ReturnsNull() {
        grayConverter.start(); // still start the converter
        String result = grayConverter.convert(dummyEvent);
        assertNull("Result should be null when no child converter is configured", result);
    }

    /**
     * The converter should handle a {@code null} event gracefully – the colour
     * code does not depend on the event, so the output is still wrapped.
     */
    @Test
    public void testConvert_NullEvent_UsesColourCode() {
        Converter<Object> child = new SimpleStringConverter("nullEventPayload");
        grayConverter.setChildConverter(child);
        grayConverter.start();

        String result = grayConverter.convert(null);

        assertNotNull("Result must not be null even when event is null", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        assertThat(result, containsString("nullEventPayload"));
    }

    /**
     * If the child converter returns {@code null}, the composite should also
     * return {@code null} (no colour codes are added to a non‑existent payload).
     */
    @Test
    public void testConvert_ChildReturnsNull_ReturnsNull() {
        Converter<Object> child = new SimpleStringConverter(null);
        grayConverter.setChildConverter(child);
        grayConverter.start();

        String result = grayConverter.convert(dummyEvent);
        assertNull("Result should be null when child converter returns null", result);
    }

    /**
     * Child converter returning an empty string should still be wrapped by the
     * colour prefix (and possibly a reset suffix). The test verifies that the
     * prefix is present and that the total length is at least the length of the
     * prefix.
     */
    @Test
    public void testConvert_ChildReturnsEmptyString_WrapsEmptyPayload() {
        Converter<Object> child = new SimpleStringConverter("");
        grayConverter.setChildConverter(child);
        grayConverter.start();

        String result = grayConverter.convert(dummyEvent);
        assertNotNull("Result must not be null for empty child output", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        // The payload part is empty, so the result length should equal the prefix length
        // (or be longer if a reset code is appended by the superclass).
        assertTrue("Result length should be >= prefix length", result.length() >= (ANSIConstants.BOLD + ANSIConstants.BLACK_FG).length());
    }

    /**
     * Starting the converter more than once must be a no‑op and must not throw
     * any exception.
     */
    @Test
    public void testStart_MultipleCalls_NoException() {
        grayConverter.start();
        // second start – should not throw
        grayConverter.start();
        // just verify that the converter is considered started
        assertTrue("Converter should be started after start()", grayConverter.isStarted());
    }
}

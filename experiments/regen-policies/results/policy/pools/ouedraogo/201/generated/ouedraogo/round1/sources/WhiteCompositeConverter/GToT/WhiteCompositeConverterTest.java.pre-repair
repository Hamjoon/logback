package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Test suite for {@link WhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Inheritance of lifecycle methods (start/stop/isStarted)</li>
 *   <li>Option handling (setOptionList / getFirstOption / getOptionList)</li>
 *   <li>Protected {@code getForegroundColorCode} behaviour (including null event handling)</li>
 * </ul>
 *
 * No mocking frameworks are used; only real objects and minimal helper subclasses
 * that are part of the test suite itself.
 */
public class WhiteCompositeConverterTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as public so it can be exercised directly.
     */
    private static class ExposedWhiteCompositeConverter extends WhiteCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple concrete implementation of {@link Converter} used only to satisfy
     * the type system when a child converter is required.  It does not rely on
     * any library internals – it merely returns a constant string.
     */
    private static class DummyConverter extends Converter<Object> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /*** 1. Basic lifecycle tests ***/

    @Test
    public void testStartStopLifecycle() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /*** 2. Option handling tests ***/

    @Test
    public void testOptionListHandling() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        // getFirstOption should return the first element
        assertEquals("First option should be returned correctly", "firstOption", converter.getFirstOption());

        // getOptionList should return the same list (by reference)
        assertSame("Option list should be the same instance that was set", options, converter.getOptionList());
    }

    /*** 3. Protected method behaviour ***/

    @Test
    public void testGetForegroundColorCodeReturnsWhiteConstant() {
        ExposedWhiteCompositeConverter converter = new ExposedWhiteCompositeConverter();

        // Normal (non‑null) event
        String result = converter.exposeGetForegroundColorCode(new Object());
        assertEquals("Foreground color code must be the WHITE constant",
                ANSIConstants.WHITE_FG, result);
    }

    @Test
    public void testGetForegroundColorCodeWithNullEvent() {
        ExposedWhiteCompositeConverter converter = new ExposedWhiteCompositeConverter();

        // Null event should be tolerated and still return the constant
        String result = converter.exposeGetForegroundColorCode(null);
        assertEquals("Foreground color code must be the WHITE constant even for null event",
                ANSIConstants.WHITE_FG, result);
    }

    /*** 4. Integration test for convert() when a child converter is present ***/

    @Test
    public void testConvertWithChildConverter() {
        // Prepare a WhiteCompositeConverter with a dummy child that returns "payload"
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        DummyConverter child = new DummyConverter("payload");
        converter.setChildConverter(child);

        // Start the converter to make it operational
        converter.start();

        // The convert() method should invoke the child and then apply the white colour code.
        // Since we cannot rely on the exact ANSI wrapping implementation (it is defined in
        // the abstract superclass), we verify that the result contains the original payload
        // and the WHITE foreground code.
        String output = converter.convert(new Object());

        // The expected format is: WHITE_FG + payload + ANSI reset (which is defined in the base class)
        // We only assert that the payload is present and that the output starts with the white code.
        assertNotNull("convert() must not return null", output);
        assertTrue("Output should start with the white foreground code",
                output.startsWith(ANSIConstants.WHITE_FG));
        assertTrue("Output should contain the child payload", output.contains("payload"));
    }

    /*** 5. Edge case: convert() without a child converter ***/

    @Test
    public void testConvertWithoutChildConverter() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.start();

        // When no child converter is set, the base implementation should gracefully handle it.
        // The contract of CompositeConverter is to return null in that situation.
        assertNull("convert() should return null when no child converter is set", converter.convert(new Object()));
    }
}

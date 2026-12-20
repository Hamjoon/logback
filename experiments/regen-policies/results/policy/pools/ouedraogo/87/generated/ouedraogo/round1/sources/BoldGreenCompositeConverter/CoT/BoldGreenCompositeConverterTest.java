package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.FormattingConverter;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }

        // The parent class provides a default implementation of write(...);
        // we do not need to override it for these tests.
    }

    /**
     * Sub‑class exposing the protected {@code getForegroundColorCode} method
     * so that it can be called from the test code.
     */
    private static class TestableBoldGreenCompositeConverter<E> extends BoldGreenCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * 1. List of public methods (inherited) that are relevant for testing:
     *
     *    - String convert(E event)               // from CompositeConverter
     *    - void setChildConverter(Converter<E>)  // from CompositeConverter
     *    - Converter<E> getChildConverter()      // from CompositeConverter
     *
     *    The class itself overrides only:
     *
     *    - protected String getForegroundColorCode(E event)
     *
     * -----------------------------------------------------------------------
     * The tests below verify:
     *   a) the overridden colour code method returns the expected constant;
     *   b) convert() correctly prefixes the child output with the ANSI bold‑green code;
     *   c) convert() behaves gracefully when the child converter returns {@code null};
     *   d) getForegroundColorCode works even when the supplied event is {@code null}.
     * -----------------------------------------------------------------------
     */

    @Test
    public void testGetForegroundColorCodeReturnsBoldGreen() {
        TestableBoldGreenCompositeConverter<Object> converter = new TestableBoldGreenCompositeConverter<>();
        String code = converter.getForegroundColorCode(new Object());
        assertThat("The colour code should be BOLD + GREEN_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
    }

    @Test
    public void testGetForegroundColorCodeWithNullEvent() {
        TestableBoldGreenCompositeConverter<Object> converter = new TestableBoldGreenCompositeConverter<>();
        // The implementation does not use the event, so null must be accepted.
        String code = converter.getForegroundColorCode(null);
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
    }

    @Test
    public void testConvertWrapsChildOutputWithBoldGreenPrefix() {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(new Object());

        // Assert
        // Expected format: <BOLD><GREEN>payload<RESET>
        // The reset code is defined in ANSIConstants as DEFAULT (or similar).  Since the
        // exact reset suffix is not part of the public API we only assert the prefix
        // and that the payload appears unchanged.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("payload"));
    }

    @Test
    public void testConvertHandlesNullChildOutputGracefully() {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        FixedStringConverter nullReturningChild = new FixedStringConverter(null);
        converter.setChildConverter(nullReturningChild);

        // Act
        String result = converter.convert(new Object());

        // Assert
        // The implementation must not throw NPE.  The safest contract is that it returns
        // only the colour prefix (and possibly the reset suffix).  We therefore only verify
        // that the result is not null and starts with the expected prefix.
        assertNotNull("Result should not be null even when child returns null", result);
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertThat(result, startsWith(expectedPrefix));
    }

    @Test
    public void testConvertWithNoChildConverter() {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // No child converter is set (i.e., getChildConverter() returns null)

        // Act
        String result = converter.convert(new Object());

        // Assert
        // The base class typically returns null when there is no child, but it must not
        // throw an exception.  We assert that the method returns null (the most common
        // contract) or an empty string – both are acceptable as long as no exception occurs.
        // Using assertTrue with a permissive condition keeps the test robust against
        // implementation details we cannot see.
        assertTrue("Result should be null or empty when no child is present",
                result == null || result.isEmpty());
    }

    @Test
    public void testSetAndGetChildConverter() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("x");
        converter.setChildConverter(child);
        assertSame("The child converter retrieved must be the same instance that was set",
                child, converter.getChildConverter());
    }

    @Test
    public void testConvertRespectsFormattingInfoWhenPresent() {
        // Some CompositeConverter implementations honour a FormattingInfo object.
        // We verify that setting a dummy FormattingInfo does not break conversion.
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("data");
        converter.setChildConverter(child);

        // The FormattingInfo class is part of the public API; we can instantiate it.
        FormatInfo fmt = new FormatInfo(0, Integer.MAX_VALUE, false);
        // The FormattingInfo is stored in the parent FormattingConverter; we use reflection
        // because there is no public setter for it in the abstract hierarchy.
        try {
            java.lang.reflect.Field f = FormattingConverter.class.getDeclaredField("formattingInfo");
            f.setAccessible(true);
            f.set(converter, fmt);
        } catch (Exception e) {
            fail("Unable to inject FormattingInfo via reflection: " + e);
        }

        String result = converter.convert(new Object());

        // The presence of FormattingInfo must not alter the colour prefix.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("data"));
    }
}

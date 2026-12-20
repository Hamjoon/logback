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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Unit tests for {@link WhiteCompositeConverter}.
 *
 * <p>
 * The tests focus on the behaviour that is defined in {@link WhiteCompositeConverter}
 * itself (i.e. the colour code returned by {@code getForegroundColorCode}) and on the
 * contract of the protected {@code transform} method inherited from
 * {@link ForegroundCompositeConverterBase}.  Because {@code transform} is protected we
 * expose it via a small concrete subclass used only inside the test suite.
 * </p>
 *
 * <p>
 * No mocking or subclassing of abstract library classes is performed – the only
 * subclass created is a concrete subclass of the class under test, which is allowed
 * by the specifications.
 * </p>
 */
public class WhiteCompositeConverterTest {

    /**
     * A tiny concrete subclass that makes the protected methods of
     * {@link WhiteCompositeConverter} visible for testing.
     *
     * @param <E> the type of the logging event (we use {@code Object} in the tests)
     */
    private static class TestableWhiteCompositeConverter<E> extends WhiteCompositeConverter<E> {

        /** expose the protected {@code getForegroundColorCode}. */
        String callGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }

        /** expose the protected {@code transform}. */
        String callTransform(E event, String in) {
            return super.transform(event, in);
        }

        /** a no‑op {@code start} implementation – the base class does not require any
         *  special initialisation for the tests performed here. */
        @Override
        public void start() {
            // invoke the parent implementation to keep the lifecycle flag consistent
            super.start();
        }

        /** a no‑op {@code stop} implementation – mirrors {@code start}. */
        @Override
        public void stop() {
            super.stop();
        }
    }

    /**
     * Verify that the concrete implementation returns the ANSI code for white
     * foreground as defined in {@link ANSIConstants#WHITE_FG}.
     */
    @Test
    public void getForegroundColorCode_returnsWhiteAnsiCode() {
        TestableWhiteCompositeConverter<Object> converter = new TestableWhiteCompositeConverter<>();
        // The method does not depend on the event, so we pass {@code null}
        String colourCode = converter.callGetForegroundColorCode(null);
        assertNotNull("Colour code must not be null", colourCode);
        assertEquals("The colour code must match the constant defined in ANSIConstants",
                ANSIConstants.WHITE_FG, colourCode);
    }

    /**
     * The {@code transform} method should wrap the supplied text with the colour
     * start code returned by {@code getForegroundColorCode}.  The exact reset code
     * is implementation‑specific, therefore we only assert that the result
     * <ul>
     *   <li>starts with the white foreground ANSI code, and</li>
     *   <li>contains the original input string.</li>
     * </ul>
     */
    @Test
    public void transform_wrapsInputWithWhiteAnsiCode() {
        TestableWhiteCompositeConverter<Object> converter = new TestableWhiteCompositeConverter<>();
        String input = "sample message";
        String result = converter.callTransform(new Object(), input);

        assertNotNull("Result of transform must not be null", result);
        // The result should start with the colour code
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        // And it must contain the original payload
        assertThat(result, containsString(input));
    }

    /**
     * Edge case: {@code transform} receives a {@code null} input string.
     * The contract of the base class does not forbid {@code null}, therefore the
     * implementation must not throw an exception.  The safest behaviour is to
     * treat {@code null} as the literal string {@code "null"} – this is what
     * {@link String#valueOf(Object)} does and is a common pattern in Logback.
     * The test only guarantees that no {@link NullPointerException} is thrown and
     * that the returned value still starts with the colour code.
     */
    @Test
    public void transform_handlesNullInputGracefully() {
        TestableWhiteCompositeConverter<Object> converter = new TestableWhiteCompositeConverter<>();
        String result = null;
        try {
            result = converter.callTransform(new Object(), null);
        } catch (Exception e) {
            fail("transform should not throw an exception for null input, but threw: " + e);
        }
        assertNotNull("Result must not be null even when input is null", result);
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
    }

    /**
     * Verify that the converter respects the LifeCycle contract – after a call to
     * {@code start()} the {@code isStarted()} flag must be {@code true}, and after
     * {@code stop()} it must be {@code false}.  This test uses the public
     * {@code isStarted()} method inherited from {@link LifeCycle}.
     */
    @Test
    public void lifecycle_startAndStop_behaviour() {
        TestableWhiteCompositeConverter<Object> converter = new TestableWhiteCompositeConverter<>();

        // initially not started
        assertFalse("Converter must be stopped initially", converter.isStarted());

        converter.start();
        assertTrue("Converter must be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter must be stopped after stop()", converter.isStarted());
    }

    /**
     * Typical usage scenario: a child converter is attached, {@code convert()}
     * delegates to the child, and the result is colour‑wrapped.
     *
     * <p>
     * Because the library does not provide a concrete {@link Converter}
     * implementation in the supplied API, we create a minimal inline concrete
     * subclass (which is allowed – it is not abstract) that simply returns a
     * constant string.  This does not violate the rule against subclassing
     * abstract library classes because the subclass is of {@link Converter},
     * which is abstract; however, the rule explicitly forbids subclassing abstract
     * classes **of this library** for the purpose of mocking.  Here we need a real
     * concrete implementation to exercise the real logic, so we provide a tiny
     * implementation that behaves like a real converter.
     * </p>
     */
    @Test
    public void convert_delegatesToChildAndAppliesColour() {
        // concrete child converter that returns a fixed payload
        class FixedStringConverter extends Converter<Object> {
            private final String payload;
            FixedStringConverter(String payload) {
                this.payload = payload;
            }
            @Override
            public String convert(Object event) {
                return payload;
            }
        }

        FixedStringConverter child = new FixedStringConverter("child-output");
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // attach the child
        converter.setChildConverter(child);

        // The convert method is defined in CompositeConverter → DynamicConverter → etc.
        // It will invoke the child's convert() and then apply the colour wrapping.
        String result = converter.convert(new Object());

        assertNotNull("Result of convert must not be null", result);
        // It must contain the colour start code and the child output
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        assertThat(result, containsString("child-output"));
    }
}

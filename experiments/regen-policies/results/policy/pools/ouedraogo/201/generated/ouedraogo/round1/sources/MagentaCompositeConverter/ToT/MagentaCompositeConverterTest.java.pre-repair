package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link MagentaCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>the interaction between {@code convert} (inherited from {@link CompositeConverter})
 *       and a child {@link Converter}</li>
 *   <li>basic {@link LifeCycle} behaviour (start/stop)</li>
 * </ul>
 *
 * <p>Only the public API (and the protected {@code transform} method, which is
 * exercised indirectly via {@code convert}) is used – no mocking or subclassing
 * of library abstract classes is performed.</p>
 */
public class MagentaCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a predefined
     * string for any event.  It also records whether {@code write} was invoked,
     * allowing us to verify that the parent class correctly delegates to the
     * child when {@code convert} is called.
     */
    private static class EchoConverter extends Converter<String> {
        private final String payload;
        private boolean writeCalled = false;

        EchoConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            // ignore the event, just return the payload
            return payload;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            writeCalled = true;
            buf.append(convert(event));
        }

        boolean isWriteCalled() {
            return writeCalled;
        }
    }

    /**
     * Verifies that {@link MagentaCompositeConverter#getForegroundColorCode(Object)}
     * returns the exact constant defined in {@link ANSIConstants#MAGENTA_FG}.
     */
    @Test
    public void testGetForegroundColorCode() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        // The method is protected; we expose it via an anonymous subclass.
        String code = converter.getForegroundColorCode("any-event");
        assertEquals("Foreground color code must match ANSI magenta constant",
                ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * Checks that {@code convert} wraps the child converter's output with the
     * magenta ANSI escape code and a reset code (ANSIConstants.DEFAULT_FG).
     *
     * The exact reset code used by {@code ForegroundCompositeConverterBase}
     * is {@link ANSIConstants#DEFAULT_FG}.  The test therefore asserts that
     * the result starts with the magenta code, contains the child payload,
     * and ends with the default (reset) code.
     */
    @Test
    public void testConvertWrapsWithMagenta() {
        // Arrange
        String childPayload = "Hello‑World";
        EchoConverter child = new EchoConverter(childPayload);
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // Set the child converter – this is the only way the composite can produce output.
        converter.setChildConverter(child);

        // Act
        String result = converter.convert("any-event");

        // Assert
        // The result must contain the magenta foreground code at the beginning.
        assertThat("Result should start with magenta ANSI code",
                result, startsWith(ANSIConstants.MAGENTA_FG));

        // The child payload must appear somewhere after the opening code.
        assertThat("Result must contain the child's payload",
                result, containsString(childPayload));

        // The result must end with the default (reset) code.
        assertThat("Result should end with the default ANSI reset code",
                result, endsWith(ANSIConstants.DEFAULT_FG));

        // Additionally, verify that the child converter's write method was exercised
        // (CompositeConverter uses write when building the final string).
        assertTrue("Child converter's write method should have been called", child.isWriteCalled());
    }

    /**
     * Ensures that the {@link LifeCycle} contract is honoured:
     * <ul>
     *   <li>initially {@code isStarted()} is {@code false}</li>
     *   <li>after {@code start()} it becomes {@code true}</li>
     *   <li>after {@code stop()} it returns to {@code false}</li>
     * </ul>
     */
    @Test
    public void testLifeCycleBehaviour() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // By contract a freshly constructed component is not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Starting the component must switch the flag.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stopping must revert the flag.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}

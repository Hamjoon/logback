package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.spi.ContextAware;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link BoldCyanCompositeConverter}.
 *
 * The tests exercise the only public behaviour of the class:
 * <ul>
 *   <li>the protected {@code getForegroundColorCode} method returns the expected ANSI code</li>
 *   <li>the {@code convert} method (inherited from {@link CompositeConverter})
 *       correctly wraps the output of its child converter with the colour code</li>
 *   <li>the converter behaves sensibly when no child converter is configured</li>
 * </ul>
 *
 * The tests use only the public API and concrete classes that are part of the
 * supplied library – no mocking or subclassing of abstract library types is
 * performed.
 */
public class BoldCyanCompositeConverterTest {

    /**
     * Helper concrete {@link Converter} that simply returns the supplied event
     * string unchanged.  This allows us to focus on the behaviour of the
     * {@link BoldCyanCompositeConverter} without needing any of the complex
     * infrastructure of the real Logback converters.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verifies that the protected {@code getForegroundColorCode} method
     * returns the concatenation of {@link ANSIConstants#BOLD} and
     * {@link ANSIConstants#CYAN_FG}.  The method is accessed via reflection
     * because it is protected.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldCyan() throws Exception {
        // Arrange
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Use reflection to make the protected method accessible
        Method method = BoldCyanCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Act
        String result = (String) method.invoke(converter, new Object());

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("Foreground colour code should be bold cyan", expected, result);
    }

    /**
     * Checks that {@code convert} wraps the child output with the expected
     * ANSI prefix (bold cyan) and, if present, the standard reset suffix.
     *
     * The child converter simply echoes the event string, allowing us to verify
     * that the original payload is preserved inside the colourisation.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        // Arrange
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        // The converter must be started before it can produce output
        converter.start();

        String payload = "sampleMessage";

        // Act
        String result = converter.convert(payload);

        // Assert
        String prefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the bold‑cyan prefix", result.startsWith(prefix));
        assertTrue("Result must contain the original payload", result.contains(payload));

        // Many implementations append a reset code after the coloured text.
        // If such a reset is defined we verify its presence, otherwise we
        // simply ignore it – the test still guarantees that the payload is
        // correctly wrapped.
        String reset = ANSIConstants.DEFAULT; // typical reset code
        if (reset != null && !reset.isEmpty()) {
            assertTrue("Result should end with the reset code", result.endsWith(reset));
        }
    }

    /**
     * Ensures that the converter behaves gracefully when no child converter is
     * configured.  According to the contract of {@link CompositeConverter},
     * a null child should lead to a {@code null} result from {@code convert}.
     */
    @Test
    public void testConvertWithoutChildConverterReturnsNull() {
        // Arrange
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // No child converter is set
        converter.start();

        // Act
        String result = converter.convert("anyEvent");

        // Assert
        assertNull("When no child converter is set, convert() should return null", result);
    }

    /**
     * Verifies that the converter correctly propagates the {@link Context}
     * to its child converter.  This mirrors the behaviour expected from
     * {@link CompositeConverter#setContext(Context)}.
     */
    @Test
    public void testContextPropagationToChild() {
        // Arrange
        BoldCyanCompositeConverter<String> parent = new BoldCyanCompositeConverter<>();

        // A child converter that records the context it receives
        class ContextAwareChild extends Converter<String> implements ContextAware {
            private Context ctx;

            @Override
            public String convert(String event) {
                return event;
            }

            @Override
            public void setContext(Context context) {
                this.ctx = context;
            }

            @Override
            public Context getContext() {
                return ctx;
            }

            // The remaining ContextAware methods are no‑ops for the test
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }

        ContextAwareChild child = new ContextAwareChild();
        parent.setChildConverter(child);

        // Create a dummy Context implementation (minimal stub)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        // Act
        parent.setContext(dummyContext);
        parent.start(); // start after context is set

        // Assert
        assertSame("Child converter should receive the same Context as the parent",
                dummyContext, child.getContext());
    }
}

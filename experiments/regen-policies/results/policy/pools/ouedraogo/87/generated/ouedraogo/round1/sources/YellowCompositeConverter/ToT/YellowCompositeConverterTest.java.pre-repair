package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link YellowCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>the colour code returned by {@code getForegroundColorCode}</li>
 *   <li>normal conversion where a child converter supplies text</li>
 *   <li>conversion when the child returns an empty string</li>
 *   <li>conversion when no child converter is set (expected {@code null} result)</li>
 * </ul>
 *
 * The tests use only the public and protected API described in the
 * specification – no additional library classes, no mocking and no subclassing
 * of abstract framework classes other than a tiny concrete {@link Converter}
 * implementation created for the purpose of the test.
 */
public class YellowCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} that always returns a predefined
     * string.  It does not participate in any formatting logic – it simply
     * supplies the raw text that the {@link YellowCompositeConverter} will
     * wrap with ANSI colour codes.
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

        // The default {@code write} implementation in {@link Converter}
        // delegates to {@code convert}, so we do not need to override it.
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method
     * via reflection.
     */
    private static String invokeGetForegroundColorCode(YellowCompositeConverter<?> converter, Object event)
            throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_returnsYellowConstant() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // No need to start the converter for this pure method call
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground colour code should be the YELLOW constant",
                ANSIConstants.YELLOW_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputInYellow() {
        // Arrange
        String childText = "sample message";
        DummyConverter child = new DummyConverter(childText);
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // The framework expects a context; a simple stub is sufficient.
        Context dummyContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
        };
        converter.setContext(dummyContext);
        child.setContext(dummyContext);

        // Wire the child and start the components (required by LifeCycle)
        converter.setChildConverter(child);
        child.start();
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull("Result must not be null when a child converter is present", result);
        assertTrue("Result must start with the yellow foreground code",
                result.startsWith(ANSIConstants.YELLOW_FG));
        assertTrue("Result must contain the original child output",
                result.contains(childText));
        // The reset/fallback colour is defined in ANSIConstants; we check that
        // the result ends with a recognised reset sequence (either DEFAULT_FG or RESET)
        boolean endsWithReset = result.endsWith(ANSIConstants.DEFAULT_FG) ||
                                result.endsWith(ANSIConstants.RESET);
        assertTrue("Result must end with a colour‑reset code", endsWithReset);
    }

    @Test
    public void testConvert_withEmptyChildOutput_returnsOnlyColourCodes() {
        // Arrange
        DummyConverter child = new DummyConverter("");
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(child);
        child.start();
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull("Result must not be null even when child returns empty string", result);
        assertEquals("When child output is empty, result should be just colour codes concatenated",
                ANSIConstants.YELLOW_FG + ANSIConstants.DEFAULT_FG, result);
    }

    @Test
    public void testConvert_withoutChild_returnsNull() {
        // Arrange
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // No child converter is set
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNull("Result should be null when no child converter is configured", result);
    }
}

package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RedCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a fixed string.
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
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(RedCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void getForegroundColorCode_returnsRedConstant() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // The method is protected, so we use reflection to call it.
        String colorCode = invokeGetForegroundColorCode(converter, null);
        // ANSIConstants.RED_FG is the expected constant.
        assertThat("Foreground color code should be the RED ANSI constant",
                colorCode, equalTo(ANSIConstants.RED_FG));
    }

    @Test
    public void convert_wrapsChildOutputWithRedAnsiCode() {
        // Arrange
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);
        // Starting the converter (LifeCycle) – many implementations require it.
        converter.start();

        // Act
        String result = converter.convert(new Object()); // event is not used by our child

        // Assert
        assertNotNull("Result must not be null", result);
        // The result should start with the red foreground code.
        assertThat(result, startsWith(ANSIConstants.RED_FG));
        // It should contain the original payload.
        assertThat(result, containsString("payload"));
        // Typically the implementation appends a reset code (ANSIConstants.DEFAULT_FG or similar).
        // We only assert that the string ends with the reset code if such a constant exists.
        // Guard against the constant not being present in this version.
        String resetCode = ANSIConstants.DEFAULT_FG; // fallback to DEFAULT_FG if defined
        if (resetCode != null) {
            assertThat(result, endsWith(resetCode));
        }
    }

    @Test
    public void convert_returnsNullWhenNoChildIsSet() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        converter.start(); // lifecycle start

        // No child converter has been set.
        String result = converter.convert(new Object());

        // According to the contract of CompositeConverter, when there is no child the
        // conversion result should be null (or empty). We verify that it is null.
        assertNull("Result should be null when no child converter is configured", result);
    }

    @Test
    public void optionListDoesNotAffectColorConversion() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("opt-test");
        converter.setChildConverter(child);
        converter.setOptionList(Collections.singletonList("ignoredOption"));
        converter.start();

        String result = converter.convert(null);

        assertNotNull(result);
        // The option list should not change the colour code.
        assertThat(result, startsWith(ANSIConstants.RED_FG));
        assertThat(result, containsString("opt-test"));
    }

    @Test
    public void toString_containsClassName() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        String s = converter.toString();
        assertThat(s, containsString(RedCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void lifecycleMethodsWorkAsExpected() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());
        converter.start();
        assertTrue("Should be started after start()", converter.isStarted());
        converter.stop();
        assertFalse("Should not be started after stop()", converter.isStarted());
    }

    @Test
    public void contextAwareMethodsDoNotThrow() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // Use a dummy context implementation (null is acceptable for this test)
        converter.setContext((Context) null);
        assertNull("Context should be null when set to null", converter.getContext());

        // The following methods are void and must not throw.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
        converter.addStatus(new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "dummy"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
        });
    }
}

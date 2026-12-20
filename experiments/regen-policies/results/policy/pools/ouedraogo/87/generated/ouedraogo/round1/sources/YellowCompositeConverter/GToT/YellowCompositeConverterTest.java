package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YellowCompositeConverterTest {

    /**
     * Simple concrete Converter used for testing. It returns a predefined string
     * (which may be {@code null} or empty) when {@code convert(..)} is called.
     */
    private static class StubConverter<E> extends Converter<E> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(E event) {
            return result;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode(..)} method
     * returns the exact constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsYellowConstant() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // The method is protected; we invoke it via reflection.
        try {
            java.lang.reflect.Method m = YellowCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String colorCode = (String) m.invoke(converter, new Object());
            assertEquals("Foreground color code should be the YELLOW constant",
                    ANSIConstants.YELLOW_FG, colorCode);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * Basic happy‑path test: a non‑null child converter returning a normal string.
     * The result must start with the yellow ANSI code and contain the child's output.
     */
    @Test
    public void testConvert_withNormalChild() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter<Object> child = new StubConverter<>("payload");
        converter.setChildConverter(child);
        converter.start(); // ensures the converter is in the started state

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null", result);
        assertThat("Result should start with yellow foreground code",
                result, startsWith(ANSIConstants.YELLOW_FG));
        assertThat("Result should contain the child output",
                result, containsString("payload"));
    }

    /**
     * Edge case: child converter returns an empty string.
     * The wrapper should still emit the colour code (and the reset code if any)
     * without throwing an exception.
     */
    @Test
    public void testConvert_childReturnsEmptyString() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter<Object> child = new StubConverter<>("");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null", result);
        assertThat("Result should start with yellow foreground code",
                result, startsWith(ANSIConstants.YELLOW_FG));
        // The only content after the colour code should be the reset code (if any)
        // or simply an empty string – we only assert that no extra characters appear.
        assertThat("Result length should be at most colour code + reset code length",
                result.length(), lessThanOrEqualTo(ANSIConstants.YELLOW_FG.length() + 10));
    }

    /**
     * Edge case: the event passed to {@code convert(..)} is {@code null}.
     * The implementation must not throw a {@link NullPointerException}.
     */
    @Test
    public void testConvert_nullEvent() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter<Object> child = new StubConverter<>("nullEvent");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(null); // event is null

        assertNotNull("Result must not be null even when event is null", result);
        assertThat("Result should start with yellow foreground code",
                result, startsWith(ANSIConstants.YELLOW_FG));
        assertThat("Result should contain the child output", result, containsString("nullEvent"));
    }

    /**
     * Edge case: no child converter is set.
     * According to the base class contract the method should not fail;
     * it should simply return the colour code (and possibly a reset code).
     */
    @Test
    public void testConvert_withoutChildConverter() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.start(); // no child is set

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null when child is missing", result);
        assertThat("Result should start with yellow foreground code",
                result, startsWith(ANSIConstants.YELLOW_FG));
        // No child output, only colour code (and possible reset). We just verify length.
        assertThat("Result length should be reasonable for a colour‑only output",
                result.length(), lessThanOrEqualTo(ANSIConstants.YELLOW_FG.length() + 10));
    }

    /**
     * Verify that the converter correctly forwards the {@code setOptionList(..)} call
     * to the underlying {@link DynamicConverter} implementation and that the option
     * can be retrieved via {@code getFirstOption()}.
     */
    @Test
    public void testOptionListPropagation() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        java.util.List<String> options = java.util.Collections.singletonList("opt1");
        converter.setOptionList(options);

        String firstOption = converter.getFirstOption();
        assertEquals("First option should be the one we set", "opt1", firstOption);
    }

    /**
     * Verify lifecycle behaviour: after {@code start()} the converter reports
     * {@code isStarted()} as {@code true} and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifecycle() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("Should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Should not be started after stop()", converter.isStarted());
    }

    /**
     * Ensure that {@code toString()} returns a non‑null, non‑empty description.
     */
    @Test
    public void testToString_notEmpty() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not return an empty string", description.trim().isEmpty());
    }
}

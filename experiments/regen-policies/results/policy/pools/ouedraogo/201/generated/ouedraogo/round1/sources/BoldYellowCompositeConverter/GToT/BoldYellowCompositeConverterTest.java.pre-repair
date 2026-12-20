package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldYellowCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from the super‑classes (start/stop, option handling,
 *       child‑converter management, conversion behaviour).</li>
 *   <li>Protected {@code getForegroundColorCode} implementation – accessed via reflection.</li>
 *   <li>Typical usage, edge cases (null child, null option list, null event) and
 *       expected exception handling.</li>
 * </ul>
 */
public class BoldYellowCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used as a child for the composite converter.
     */
    private static class DummyConverter extends Converter<String> {
        private final String payload;
        DummyConverter(String payload) {
            this.payload = payload;
        }
        @Override
        public String convert(String event) {
            // ignore the event – just return the preset payload (could be null)
            return payload;
        }
    }

    /**
     * Helper to obtain the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(BoldYellowCompositeConverter<String> converter, String event) {
        try {
            java.lang.reflect.Method m = BoldYellowCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** ----------------------------------------------------------------------
     *  1. Verify that the protected colour‑code method returns the expected
     *     ANSI sequence.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCode() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertEquals("Foreground colour code must be BOLD + YELLOW_FG",
                ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, code);
    }

    /** ----------------------------------------------------------------------
     *  2. Typical usage: set a child converter and ensure the colour code appears
     *     as a prefix of the final converted string.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertWithChildProducesColourisedOutput() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        String childText = "payload";
        converter.setChildConverter(new DummyConverter(childText));

        // The event itself is irrelevant for this converter – we pass null.
        String result = converter.convert(null);

        // Expected prefix – colour code – must be present at the start.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertNotNull("Result must not be null when a child is present", result);
        assertTrue("Result should start with the ANSI colour prefix",
                result.startsWith(expectedPrefix));

        // The payload from the child must appear somewhere in the result.
        assertTrue("Result should contain the child payload", result.contains(childText));
    }

    /** ----------------------------------------------------------------------
     *  3. Edge case: no child converter set – the composite should safely return
     *     {@code null} rather than throwing a {@link NullPointerException}.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        // No child is set here.
        String result = converter.convert("event");
        assertNull("When no child converter is set, convert() should return null", result);
    }

    /** ----------------------------------------------------------------------
     *  4. Lifecycle – start/stop/isStarted behaviour.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testLifecycleMethods() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        // Initially not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the component.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /** ----------------------------------------------------------------------
     *  5. Option handling – setting a null option list and retrieving the first
     *     option must not throw exceptions; {@code getFirstOption()} should return
     *     {@code null} in this case.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testOptionListHandlingWithNull() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        // Setting a null option list is allowed – the implementation should cope.
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // Setting an empty list should also result in a null first option.
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for an empty option list", converter.getFirstOption());

        // Non‑empty list – first option should be returned correctly.
        List<String> opts = Collections.singletonList("sampleOption");
        converter.setOptionList(opts);
        assertEquals("First option must match the first element of the list",
                "sampleOption", converter.getFirstOption());
    }

    /** ----------------------------------------------------------------------
     *  6. Child‑converter management – verify getter/setter work and that the
     *     converter can be replaced at runtime.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testChildConverterGetterSetter() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        DummyConverter child1 = new DummyConverter("first");
        DummyConverter child2 = new DummyConverter("second");

        converter.setChildConverter(child1);
        assertSame("Getter should return the previously set child", child1, converter.getChildConverter());

        // Replace with another child.
        converter.setChildConverter(child2);
        assertSame("Getter should reflect the newly set child", child2, converter.getChildConverter());
    }

    /** ----------------------------------------------------------------------
     *  7. FormattingInfo handling – ensure the inherited formatting info can be
     *     set and retrieved without side effects.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testFormattingInfoPropagation() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        FormatInfo fmtInfo = new FormatInfo(0, 10, true);
        converter.setFormattingInfo(fmtInfo);
        assertSame("FormattingInfo should be the same instance that was set",
                fmtInfo, converter.getFormattingInfo());
    }

    /** ----------------------------------------------------------------------
     *  8. ContextAware behaviour – setting and retrieving a {@link Context}
     *     must work; passing {@code null} must be tolerated.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testContextAwareMethods() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        // Initially context is null.
        assertNull("Context should be null before being set", converter.getContext());

        // Set a dummy context (using an anonymous subclass because Context is an interface).
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(dummyContext);
        assertSame("Context getter must return the instance that was set", dummyContext, converter.getContext());

        // Setting null context should be allowed and result in a null value afterwards.
        converter.setContext(null);
        assertNull("Context should be null after setting null", converter.getContext());
    }

    /** ----------------------------------------------------------------------
     *  9. toString() – ensure the overridden method from {@link CompositeConverter}
     *     does not throw and returns a non‑null description.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToStringIsNonNull() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
        assertTrue("toString() should contain class name", description.contains(BoldYellowCompositeConverter.class.getSimpleName()));
    }
}

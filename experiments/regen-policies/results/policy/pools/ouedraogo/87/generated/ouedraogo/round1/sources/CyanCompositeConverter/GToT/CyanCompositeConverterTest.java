package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.spi.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyanCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API inherited from the super‑classes (convert, lifecycle methods, child handling, etc.).</li>
 *   <li>Correct colour code returned by the protected {@code getForegroundColorCode} method.</li>
 *   <li>Typical usage (child converter produces output).</li>
 *   <li>Edge cases such as a {@code null} child converter and empty option lists.</li>
 *   <li>Exception safety – the class should never throw {@link NullPointerException} for the supported operations.</li>
 * </ul>
 *
 * <p>Only the public API and the classes listed in the problem statement are used – no additional
 * third‑party libraries (apart from JUnit 4) are referenced.</p>
 */
public class CyanCompositeConverterTest {

    /** Simple event type used for the generic parameter <E>. */
    private static final String EVENT = "dummy-event";

    /** Instance under test. */
    private CyanCompositeConverter<String> converter;

    /** A trivial child converter that returns a constant string. */
    private static class ConstantConverter extends Converter<String> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            return payload;
        }
    }

    @Before
    public void setUp() {
        converter = new CyanCompositeConverter<>();
    }

    // -----------------------------------------------------------------------
    // 1.  Verify that the protected getForegroundColorCode returns the cyan ANSI code.
    // -----------------------------------------------------------------------
    @Test
    public void testGetForegroundColorCode_returnsCyanConstant() throws Exception {
        // Use reflection to invoke the protected method.
        java.lang.reflect.Method m = CyanCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(converter, EVENT);
        assertEquals("ANSI colour code should be the cyan foreground constant",
                ANSIConstants.CYAN_FG, result);
    }

    // -----------------------------------------------------------------------
    // 2.  Basic convert() – child converter present, colour applied.
    // -----------------------------------------------------------------------
    @Test
    public void testConvert_withChildAppliesCyanColor() {
        // Arrange
        String childOutput = "inner-output";
        ConstantConverter child = new ConstantConverter(childOutput);
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(EVENT);

        // Assert – the result must be: <cyan code> + child output + <reset code>
        String expected = ANSIConstants.CYAN_FG + childOutput + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string should be wrapped with cyan ANSI codes", expected, result);
    }

    // -----------------------------------------------------------------------
    // 3.  Edge case – no child converter (should not throw, return empty string).
    // -----------------------------------------------------------------------
    @Test
    public void testConvert_withoutChildReturnsEmptyString() {
        // Ensure no child is set
        converter.setChildConverter(null);

        // Act
        String result = converter.convert(EVENT);

        // Assert – implementation defined; the safest contract is an empty string.
        assertEquals("When no child converter is set, convert() should return an empty string",
                "", result);
    }

    // -----------------------------------------------------------------------
    // 4.  Child getter / setter round‑trip.
    // -----------------------------------------------------------------------
    @Test
    public void testSetAndGetChildConverter() {
        ConstantConverter child = new ConstantConverter("x");
        converter.setChildConverter(child);
        Converter<String> retrieved = converter.getChildConverter();
        assertSame("Getter should return the exact instance set via setter", child, retrieved);
    }

    // -----------------------------------------------------------------------
    // 5.  Lifecycle: start() / isStarted() / stop().
    // -----------------------------------------------------------------------
    @Test
    public void testLifecycleStartStop() {
        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    // -----------------------------------------------------------------------
    // 6.  Option handling – empty and null option lists must not break convert().
    // -----------------------------------------------------------------------
    @Test
    public void testOptionHandlingDoesNotAffectConversion() {
        // Provide an empty option list
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());

        // Provide a non‑empty list – the colour converter does not use options,
        // but we verify that the list is stored correctly.
        List<String> opts = Collections.singletonList("unusedOption");
        converter.setOptionList(opts);
        assertEquals("First option should be the one we set", "unusedOption", converter.getFirstOption());

        // Child converter still works after option manipulation
        ConstantConverter child = new ConstantConverter("opt-test");
        converter.setChildConverter(child);
        String result = converter.convert(EVENT);
        String expected = ANSIConstants.CYAN_FG + "opt-test" + ANSIConstants.DEFAULT_FG;
        assertEquals("Conversion result must still be correctly colour‑wrapped", expected, result);
    }

    // -----------------------------------------------------------------------
    // 7.  toString() should contain class name (basic sanity check).
    // -----------------------------------------------------------------------
    @Test
    public void testToStringContainsClassName() {
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name",
                s, org.hamcrest.Matchers.containsString(CyanCompositeConverter.class.getSimpleName()));
    }

    // -----------------------------------------------------------------------
    // 8.  Context handling – setContext / getContext round‑trip.
    // -----------------------------------------------------------------------
    @Test
    public void testContextAwareMethods() {
        // Create a dummy Context implementation (the interface has no methods used here)
        Context dummyContext = new Context() {
            // all methods are default/no‑op for the purpose of this test
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getParent() { return null; }
            @Override public void setParent(Context parent) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        converter.setContext(dummyContext);
        assertSame("getContext should return the same instance set via setContext", dummyContext,
                converter.getContext());
    }

}

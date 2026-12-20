package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link WhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API inherited from the super‑classes</li>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>normal conversion flow with a child converter</li>
 *   <li>edge‑case handling (null child, null event, empty option list, etc.)</li>
 *   <li>LifeCycle methods (start / stop)</li>
 *   <li>toString representation</li>
 * </ul>
 */
public class WhiteCompositeConverterTest {

    /** Simple {@link Converter} that always returns a fixed string. */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixedResult;

        FixedStringConverter(String fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public String convert(Object event) {
            // the event is ignored – we only care about the returned string
            return fixedResult;
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} method returns the
     * exact constant defined for white foreground colour.
     */
    @Test
    public void testGetForegroundColorCode_returnsWhiteConstant() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // the argument is irrelevant – the method does not use it
        String colorCode = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground colour code should be the WHITE constant",
                ANSIConstants.WHITE_FG, colorCode);
    }

    /**
     * Normal conversion: a child converter is set, {@code convert} must delegate
     * to the child and wrap its output with the white ANSI escape sequence.
     */
    @Test
    public void testConvertWrapsChildOutputWithWhiteColorCode() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));

        String result = converter.convert(new Object());

        assertNotNull("Result should never be null", result);
        // The result must contain the colour code and the child payload.
        assertTrue("Result should start with the white colour code",
                result.startsWith(ANSIConstants.WHITE_FG));
        assertTrue("Result should contain the child converter output",
                result.contains("payload"));
    }

    /**
     * Edge case – no child converter has been supplied.
     * According to the implementation contract of {@link CompositeConverter},
     * a {@code NullPointerException} is expected when {@code convert} tries to
     * invoke the missing child.
     */
    @Test
    public void testConvertWithNullChildConverterThrowsException() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // deliberately do NOT call setChildConverter(...)
        try {
            converter.convert(new Object());
            fail("Expected NullPointerException when child converter is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /**
     * Edge case – the event argument itself is {@code null}.
     * The child converter used in this test ignores the event, therefore the
     * conversion should still succeed and still contain the colour code.
     */
    @Test
    public void testConvertWithNullEvent() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));

        String result = converter.convert(null);

        assertNotNull("Result should not be null even when event is null", result);
        assertTrue("Result must still start with the white colour code",
                result.startsWith(ANSIConstants.WHITE_FG));
        assertTrue("Result must still contain the child payload",
                result.contains("payload"));
    }

    /**
     * Verify the {@link LifeCycle} contract: {@code start()} puts the component
     * into the started state and {@code stop()} clears it.
     */
    @Test
    public void testLifecycleStartStop() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Test handling of option lists – they are stored and the first option can be
     * retrieved via {@code getFirstOption()}.
     */
    @Test
    public void testOptionListPropagation() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        List<String> options = Collections.singletonList("opt");
        converter.setOptionList(options);

        assertEquals("First option must be returned correctly", "opt", converter.getFirstOption());
        assertEquals("Option list must be the same instance that was set", options, converter.getOptionList());
    }

    /**
     * The {@code toString()} implementation of {@link CompositeConverter}
     * includes the class name; this test ensures that the string representation
     * is not empty and mentions the concrete class.
     */
    @Test
    public void testToStringContainsClassName() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String description = converter.toString();

        assertThat("toString() should contain the simple class name",
                description, Matchers.containsString(WhiteCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that the converter works correctly when a {@link Context} is set.
     * The context itself is not used by the colour logic, but the setter/getter
     * must behave as declared by {@link ContextAware}.
     */
    @Test
    public void testContextAwareSetAndGetContext() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – only the methods required for compilation.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        converter.setContext(dummyContext);
        assertSame("The context returned must be the same instance that was set",
                dummyContext, converter.getContext());
    }
}

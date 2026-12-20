package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link GreenCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correctness of the overridden {@code getForegroundColorCode}</li>
 *   <li>Behaviour of {@code convert} when a child converter is present</li>
 *   <li>Behaviour when the child converter is {@code null}</li>
 *   <li>Life‑cycle handling (start / stop / isStarted)</li>
 *   <li>Option list handling (setOptionList / getFirstOption)</li>
 *   <li>Robustness against {@code null} events</li>
 * </ul>
 *
 * No mocking frameworks are used – concrete helper classes are defined
 * inside the test file as required by the specification.
 */
public class GreenCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            // The event is ignored – we just return the payload.
            return payload;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} always returns the green ANSI code.
     */
    @Test
    public void testGetForegroundColorCode_returnsGreenConstant() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // The method does not use the event argument, therefore we pass null.
        String code = converter.getForegroundColorCode(null);
        assertEquals("The foreground colour code must be the green constant",
                ANSIConstants.GREEN_FG, code);
    }

    /**
     * When a child converter is set, {@code convert} must wrap the child's output
     * with the green colour code and the reset code (default foreground).
     */
    @Test
    public void testConvertWrapsChildOutputWithGreen() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Use a deterministic child that returns a known string.
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // The event object is irrelevant for this test – we use null.
        String result = converter.convert(null);

        // Expected format: GREEN_FG + child-output + DEFAULT_FG
        String expected = ANSIConstants.GREEN_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted output should be wrapped with green and reset codes", expected, result);
    }

    /**
     * If no child converter is supplied, the base implementation should simply
     * return the input string unchanged (i.e. no colour codes are added).
     * This behaviour is defined by {@link ForegroundCompositeConverterBase}.
     */
    @Test
    public void testConvertWithoutChildReturnsInputUnchanged() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // No child converter is set – the default behaviour should be a pass‑through.
        String input = "raw‑message";
        // The base class' {@code transform} method receives the raw message as the
        // second argument; we trigger it via {@code convert}.
        String result = converter.convert(input);
        assertEquals("When no child is present, convert should return the original input",
                input, result);
    }

    /**
     * Life‑cycle methods must toggle the started flag correctly.
     */
    @Test
    public void testLifeCycleStartStop() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Initially not started.
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // Start the converter.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter.
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * Verify that option handling works as expected.
     */
    @Test
    public void testOptionListHandling() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        assertEquals("First option must be returned by getFirstOption()",
                "firstOption", converter.getFirstOption());

        // The internal list should be the same instance (no defensive copy required by spec).
        assertSame("Option list returned by getOptionList() must be the same as set",
                options, converter.getOptionList());
    }

    /**
     * Ensure that passing a {@code null} event does not cause a NullPointerException
     * when a child converter is present – the child receives the same {@code null}
     * event and its output is still wrapped correctly.
     */
    @Test
    public void testConvertWithNullEventAndChild() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("null‑event‑output");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        String expected = ANSIConstants.GREEN_FG + "null‑event‑output" + ANSIConstants.DEFAULT_FG;
        assertEquals("Conversion with null event should still wrap child's output", expected, result);
    }

    /**
     * Verify that the {@code toString()} implementation inherited from
     * {@link CompositeConverter} never returns {@code null}.
     */
    @Test
    public void testToStringNeverNull() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }

    /**
     * The converter implements {@link ContextAware}. Setting and retrieving a
     * {@link Context} must work without throwing exceptions.
     */
    @Test
    public void testContextAwareSetGet() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub – all methods are default/no‑op.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(dummyContext);
        assertSame("getContext() must return the previously set Context", dummyContext, converter.getContext());
    }
}

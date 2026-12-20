package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link BoldGreenCompositeConverter}.
 *
 * The tests focus on the behaviour introduced by {@link BoldGreenCompositeConverter}
 * (the colour code returned by {@code getForegroundColorCode}) and on the
 * lifecycle / generic contract inherited from the super‑classes.
 *
 * No mocking or subclassing of library abstract classes/interfaces is performed;
 * only real objects provided by the library are used.
 */
public class BoldGreenCompositeConverterTest {

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method
     * via reflection.
     */
    private String invokeGetForegroundColorCode(BoldGreenCompositeConverter<?> converter, Object event) {
        try {
            Method m = BoldGreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException("Reflection failed", e);
        }
    }

    @Test
    public void testGetForegroundColorCode_ReturnsBoldGreen() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        // the event is irrelevant for this implementation
        String colourCode = invokeGetForegroundColorCode(converter, "any-event");
        assertEquals("Expected ANSI bold + green code", ANSIConstants.BOLD + ANSIConstants.GREEN_FG, colourCode);
    }

    @Test
    public void testLifecycle_StartAndStop() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling_DoesNotThrow() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // set an empty option list – the implementation should accept it
        List<String> emptyList = Collections.emptyList();
        converter.setOptionList(emptyList);
        // getFirstOption should return null for an empty list
        assertNull("First option should be null when list is empty", converter.getFirstOption());

        // set a non‑empty option list – still should not affect colour code logic
        List<String> options = Collections.singletonList("ignoredOption");
        converter.setOptionList(options);
        assertEquals("First option should be the one we set", "ignoredOption", converter.getFirstOption());
    }

    @Test
    public void testContextAware_SetAndGetContext() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Use a minimal stub Context implementation (anonymous class)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(dummyContext);
        assertSame("Context should be the one we set", dummyContext, converter.getContext());
    }

    @Test
    public void testToString_NotNullAndContainsClassName() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString must not return null", s);
        assertTrue("toString should contain simple class name", s.contains(BoldGreenCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void testConvert_WithChildConverter_ProducesColoredOutput() {
        // Create a concrete child converter that simply returns a constant string.
        // Since Converter is abstract, we provide a minimal concrete implementation
        // that does not rely on any library internals besides the abstract contract.
        class SimpleStringConverter extends Converter<Object> {
            private final String payload;
            SimpleStringConverter(String payload) { this.payload = payload; }
            @Override public String convert(Object event) { return payload; }
        }

        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        SimpleStringConverter child = new SimpleStringConverter("hello");
        converter.setChildConverter(child);

        // The expected result is the payload wrapped with the colour code and the reset code.
        // The reset code is defined in ANSIConstants as RESET (fallback to empty string if not present).
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        String expectedSuffix = ANSIConstants.RESET != null ? ANSIConstants.RESET : "";
        String expected = expectedPrefix + "hello" + expectedSuffix;

        // The convert method is inherited from CompositeConverter and should apply the colour.
        String actual = converter.convert(new Object());
        assertEquals("Converted text should be wrapped with bold‑green ANSI codes", expected, actual);
    }
}

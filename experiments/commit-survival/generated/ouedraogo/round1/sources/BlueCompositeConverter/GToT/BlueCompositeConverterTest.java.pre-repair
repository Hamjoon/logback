package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlueCompositeConverterTest {

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /** Simple concrete Converter that just returns the event string. */
    private static class EchoStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /** Subclass that exposes the protected getForegroundColorCode method. */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<String> {
        String invokeGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    /* -------------------------------------------------------------
     * 1. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String code = converter.invokeGetForegroundColorCode("anyEvent");
        assertEquals("Foreground colour code must be BLUE_FG",
                ANSIConstants.BLUE_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithBlueCode() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        EchoStringConverter child = new EchoStringConverter();
        converter.setChildConverter(child);

        String event = "hello";
        String result = converter.convert(event);

        // The result must start with the blue ANSI code and contain the original text
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, containsString(event));
    }

    @Test
    public void testChildGetterSetter() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        EchoStringConverter child = new EchoStringConverter();
        converter.setChildConverter(child);
        assertSame("Getter must return the same instance set via setter",
                child, converter.getChildConverter());
    }

    @Test
    public void testToString_isNotNull() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }

    @Test
    public void testLifecycle_startStop_isStarted() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        // calling start() again must stay started and not throw
        converter.start();
        assertTrue("Repeated start() must keep it started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());

        // calling stop() again must stay stopped and not throw
        converter.stop();
        assertFalse("Repeated stop() must keep it stopped", converter.isStarted());
    }

    @Test
    public void testOptionList_handling() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        converter.setOptionList(options);

        assertEquals("getFirstOption() must return the first element",
                "first", converter.getFirstOption());

        assertSame("getOptionList() must return the same list instance",
                options, converter.getOptionList());
    }

    @Test
    public void testOptionList_empty_returnsNullFirstOption() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        converter.setOptionList(Collections.emptyList());
        assertNull("Empty option list must give null first option",
                converter.getFirstOption());
    }

    @Test
    public void testContextAware_methods_doNotThrow() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        // Use a minimal Context implementation (anonymous class)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
            @Override public boolean isPackagingDataEnabled() { return false; }
        };

        // No assertions – the test passes if none of the calls throw.
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());

        converter.addInfo("info message");
        converter.addInfo("info with ex", new RuntimeException());
        converter.addWarn("warn message");
        converter.addWarn("warn with ex", new IllegalStateException());
        converter.addError("error message");
        converter.addError("error with ex", new NullPointerException());
    }

    /* -------------------------------------------------------------
     * 2. Edge‑case tests
     * ------------------------------------------------------------- */

    @Test
    public void testConvert_withNullChild_returnsNull() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // deliberately do NOT set a child converter
        String result = converter.convert("anything");
        assertNull("When child converter is null, convert() should return null", result);
    }

    @Test
    public void testConvert_withNullEvent_doesNotThrow() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        EchoStringConverter child = new EchoStringConverter();
        converter.setChildConverter(child);

        // The child converter will receive a null event and return null.
        // The composite converter must handle it gracefully.
        String result = converter.convert(null);
        // Expected: blue code + "null" (or simply null). We accept either as long as no NPE.
        if (result != null) {
            assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        } else {
            // null is also acceptable – just verify that the method didn't throw.
            assertNull(result);
        }
    }

    @Test
    public void testGetForegroundColorCode_withNullEvent_alwaysBlue() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String code = converter.invokeGetForegroundColorCode(null);
        assertEquals("Even with a null event the colour code must be BLUE_FG",
                ANSIConstants.BLUE_FG, code);
    }
}

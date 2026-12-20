package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlackCompositeConverterTest {

    /**
     * Helper converter that simply returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    /**
     * Verify that the concrete implementation returns the expected ANSI
     * constant for black foreground colour.
     */
    @Test
    public void testGetForegroundColorCode_returnsBlackConstant() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // The method is protected, we access it via reflection.
        try {
            java.lang.reflect.Method m = BlackCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, new Object());
            assertThat("The colour code should be the black foreground constant",
                    result, is(equalTo(ANSIConstants.BLACK_FG)));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * Ensure that the child converter can be set and retrieved correctly.
     */
    @Test
    public void testSetAndGetChildConverter() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);
        assertSame("Child converter should be the one that was set", child,
                converter.getChildConverter());
    }

    /**
     * When a child converter is present, {@code convert()} should wrap the child
     * output with the black ANSI escape code. The exact reset code is not part
     * of the public contract, therefore we only assert that the result contains
     * the black code and the child output in the correct order.
     */
    @Test
    public void testConvertWithChild_returnsWrappedString() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // invoke convert – the input event can be any object (null is also legal)
        String result = converter.convert(new Object());

        // Expected pattern: BLACK_FG + child output + (optional reset code)
        assertThat("Result should start with the black colour code",
                result, startsWith(ANSIConstants.BLACK_FG));
        assertThat("Result should contain the child payload after the colour code",
                result, containsString("payload"));
        // The reset code (if any) should be at the end; we only check that the
        // string is longer than the raw child output.
        assertTrue("Result should be longer than the raw child output",
                result.length() > "payload".length());
    }

    /**
     * The converter should tolerate a {@code null} event object and still delegate
     * to the child converter (which may ignore the event). The returned string
     * must still be wrapped with the colour code.
     */
    @Test
    public void testConvertWithNullEvent() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("null-event");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        assertThat(result, startsWith(ANSIConstants.BLACK_FG));
        assertThat(result, containsString("null-event"));
    }

    /**
     * If no child converter is configured, the default behaviour of
     * {@code CompositeConverter.convert()} is to return {@code null}. This test
     * confirms that the concrete class does not introduce a NPE.
     */
    @Test
    public void testConvertWithoutChildConverter_returnsNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // No child converter is set.
        String result = converter.convert(new Object());
        assertNull("When no child converter is set, convert() should return null", result);
    }

    /**
     * Verify that the converter can be started and stopped without throwing
     * exceptions (LifeCycle contract). Although the concrete class does not
     * override start/stop, the methods are inherited from DynamicConverter.
     */
    @Test
    public void testLifecycleStartStop() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // start should not throw
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        // stop should not throw
        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * The converter implements {@code ContextAware}. Setting a context should
     * not affect the colour‑wrapping behaviour, but the getter must return the
     * same instance that was set.
     */
    @Test
    public void testContextAwareSetGetContext() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all other methods are default/no‑op.
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };
        converter.setContext(dummyContext);
        assertSame("The context retrieved should be the one that was set", dummyContext,
                converter.getContext());
    }

    /**
     * Test that option handling (inherited from DynamicConverter) does not
     * interfere with colour conversion. We simply set a dummy option list and
     * verify that {@code getFirstOption()} returns the expected value.
     */
    @Test
    public void testOptionHandling() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("opt1"));
        assertEquals("First option should be 'opt1'", "opt1", converter.getFirstOption());
    }

    /**
     * Ensure that {@code toString()} returns a non‑null, non‑empty string that
     * contains the class name – this is the default behaviour of
     * {@code CompositeConverter}.
     */
    @Test
    public void testToStringContainsClassName() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() should not return null", s);
        assertThat("toString() should contain the simple class name",
                s, containsString(BlackCompositeConverter.class.getSimpleName()));
    }
}

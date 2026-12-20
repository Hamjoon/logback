package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class YellowCompositeConverterTest {

    /** Simple concrete Converter used as a child in the tests. */
    private static class DummyConverter extends Converter<Object> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            // ignore the event, just return the predefined payload
            return payload;
        }
    }

    /**
     * Verify that the overridden method returns the exact ANSI constant for yellow.
     */
    @Test
    public void testGetForegroundColorCodeReturnsYellowConstant() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // The method is protected in the base class, so we invoke it via reflection.
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, new Object());
            assertEquals("Foreground color code must be the yellow ANSI code",
                    ANSIConstants.YELLOW_FG, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * When a child converter is present, {@code convert()} must wrap the child's output
     * with the yellow foreground code and the default foreground reset code.
     */
    @Test
    public void testConvertWrapsChildOutputWithAnsiCodes() {
        YellowCompositeConverter<Object> yellow = new YellowCompositeConverter<>();
        DummyConverter child = new DummyConverter("payload");
        yellow.setChildConverter(child);

        String result = yellow.convert(new Object());

        // Expected format: YELLOW_FG + child output + DEFAULT_FG
        String expected = ANSIConstants.YELLOW_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string should be wrapped with ANSI colour codes", expected, result);
    }

    /**
     * If no child converter is set, {@code convert()} should return {@code null}
     * (the default behaviour of {@link CompositeConverter} when the child is missing).
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        YellowCompositeConverter<Object> yellow = new YellowCompositeConverter<>();
        assertNull("convert() must return null when child converter is not set", yellow.convert(new Object()));
    }

    /**
     * Verify that the lifecycle methods are correctly delegated to the underlying
     * {@link DynamicConverter} implementation.
     */
    @Test
    public void testLifecycleStartStop() {
        YellowCompositeConverter<Object> yellow = new YellowCompositeConverter<>();

        assertFalse("Initially not started", yellow.isStarted());

        yellow.start();
        assertTrue("After start() it must be started", yellow.isStarted());

        yellow.stop();
        assertFalse("After stop() it must not be started", yellow.isStarted());
    }

    /**
     * Ensure that option handling works – the first option should be returned
     * by {@code getFirstOption()} after a list has been supplied.
     */
    @Test
    public void testOptionListHandling() {
        YellowCompositeConverter<Object> yellow = new YellowCompositeConverter<>();

        List<String> options = Collections.singletonList("myOption");
        yellow.setOptionList(options);

        assertEquals("First option must be returned correctly", "myOption", yellow.getFirstOption());
        assertSame("Option list must be the same instance that was set", options, yellow.getOptionList());
    }

    /**
     * The converter must correctly propagate the {@link Context} to its child.
     */
    @Test
    public void testContextPropagationToChild() {
        YellowCompositeConverter<Object> yellow = new YellowCompositeConverter<>();
        DummyConverter child = new DummyConverter("x");
        yellow.setChildConverter(child);

        Context dummyContext = new Context() {
            // Minimal stub implementation – only the methods required for the test are overridden.
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            @Override public List<Status> getStatusManager() { return Collections.emptyList(); }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        yellow.setContext(dummyContext);
        assertSame("Child should receive the same context as its parent", dummyContext, child.getContext());
    }
}

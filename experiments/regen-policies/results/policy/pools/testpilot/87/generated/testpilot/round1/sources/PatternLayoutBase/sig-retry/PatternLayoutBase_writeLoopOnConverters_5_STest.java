package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for the protected {@code writeLoopOnConverters(E)} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_writeLoopOnConverters_5_STest {

    /**
     * Simple concrete implementation of {@link PatternLayoutBase} for {@link String} events.
     * Provides a minimal {@code getDefaultConverterMap()} implementation that supports the
     * {@code %msg} converter used in the test.
     */
    private static class TestStringLayout extends PatternLayoutBase<String> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The %msg converter is required for the test.  IdentityCompositeConverter simply
            // returns the event's {@code toString()} value, which is sufficient for a String event.
            Map<String, String> map = new HashMap<>();
            map.put("msg", IdentityCompositeConverter.class.getName());
            return map;
        }
    }

    @Test
    public void testWriteLoopOnConverters() throws Exception {
        // Prepare a layout with a pattern that contains a literal and the %msg converter.
        TestStringLayout layout = new TestStringLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setPattern("prefix-%msg-suffix");
        layout.start(); // forces parsing and creation of the converter chain

        // Access the protected method via reflection.
        Method writeLoopMethod = PatternLayoutBase.class
                .getDeclaredMethod("writeLoopOnConverters", Object.class);
        writeLoopMethod.setAccessible(true);

        // Invoke the method with a sample event.
        String event = "HELLO";
        String result = (String) writeLoopMethod.invoke(layout, event);

        // Verify that the literal parts and the message are correctly concatenated.
        assertEquals("prefix-HELLO-suffix", result);
    }
}

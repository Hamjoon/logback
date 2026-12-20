package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * defined in {@link BoldMagentaCompositeConverter}.
     */
    private String invokeGetForegroundColorCode(BoldMagentaCompositeConverter<?> converter,
                                                Object event) throws Exception {
        Method m = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * A minimal child {@link Converter} that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * A child {@link Converter} that deliberately returns {@code null}
     * to test how the composite handles a null child output.
     */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * --------------------------------------------------------------------
     * 1.  PUBLIC METHOD LIST (inherited & declared)
     * --------------------------------------------------------------------
     *
     * From {@link BoldMagentaCompositeConverter} (none declared)
     *
     * Inherited public methods:
     *   - String convert(E event)                     // from CompositeConverter
     *   - void setChildConverter(Converter<E> child) // from CompositeConverter
     *   - Converter<E> getChildConverter()            // from CompositeConverter
     *   - String toString()                           // from CompositeConverter
     *   - void start()                                // from DynamicConverter / LifeCycle
     *   - void stop()                                 // from DynamicConverter / LifeCycle
     *   - boolean isStarted()                         // from DynamicConverter / LifeCycle
     *   - void setOptionList(List<String>)            // from DynamicConverter
     *   - String getFirstOption()                     // from DynamicConverter
     *   - void setContext(Context)                    // from ContextAware
     *   - Context getContext()                        // from ContextAware
     *   - void addInfo(String)                        // from ContextAware
     *   - void addInfo(String, Throwable)             // from ContextAware
     *   - void addWarn(String)                        // from ContextAware
     *   - void addWarn(String, Throwable)             // from ContextAware
     *   - void addError(String)                       // from ContextAware
     *   - void addError(String, Throwable)            // from ContextAware
     *
     * --------------------------------------------------------------------
     * The tests below cover the most relevant behaviours:
     *   • The protected colour‑code method returns the expected ANSI codes.
     *   • {@code convert(...)} correctly wraps the child output with those codes.
     *   • Edge cases: null child, null event, child returning null.
     *   • Life‑cycle start/stop semantics.
     * --------------------------------------------------------------------
     */

    // --------------------------------------------------------------------
    // 2. BASIC TEST: colour‑code method returns BOLD + MAGENTA_FG
    // --------------------------------------------------------------------
    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
    }

    // --------------------------------------------------------------------
    // 3. BASIC TEST: convert() wraps child output with colour codes
    // --------------------------------------------------------------------
    @Test
    public void testConvert_wrapsChildOutputWithBoldMagenta() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // child that simply returns "payload"
        converter.setChildConverter(new ConstantConverter("payload"));

        String result = converter.convert(new Object());

        // Expected prefix and suffix (suffix is the reset code defined in the base class;
        // we do not know its exact value, but we can assert that the result starts with
        // the colour code and contains the payload).
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertThat(result, containsString("payload"));
    }

    // --------------------------------------------------------------------
    // 4. EDGE CASE: no child converter attached
    // --------------------------------------------------------------------
    @Test
    public void testConvert_withoutChild_returnsNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // deliberately do NOT set a child converter
        String result = converter.convert(new Object());
        // The contract of CompositeConverter is to return null when there is no child.
        assertNull(result);
    }

    // --------------------------------------------------------------------
    // 5. EDGE CASE: child converter returns null
    // --------------------------------------------------------------------
    @Test
    public void testConvert_childReturnsNull_handlesGracefully() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert(new Object());

        // The base class should still prepend the colour code even if the payload is null.
        // We therefore expect a non‑null string that starts with the colour code.
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
    }

    // --------------------------------------------------------------------
    // 6. EDGE CASE: null event passed to convert()
    // --------------------------------------------------------------------
    @Test
    public void testConvert_nullEvent_doesNotThrow() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("any"));

        // The implementation should be tolerant of a null event.
        // We simply assert that no exception is thrown and a string is returned.
        String result = converter.convert(null);
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertThat(result, containsString("any"));
    }

    // --------------------------------------------------------------------
    // 7. LIFE‑CYCLE TESTS
    // --------------------------------------------------------------------
    @Test
    public void testLifecycle_startAndStop() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    // --------------------------------------------------------------------
    // 8. OPTION LIST HANDLING (basic sanity check)
    // --------------------------------------------------------------------
    @Test
    public void testOptionList_getFirstOption() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("firstOption"));
        assertEquals("firstOption", converter.getFirstOption());
    }

    // --------------------------------------------------------------------
    // 9. CONTEXT AWARENESS (simple set / get)
    // --------------------------------------------------------------------
    @Test
    public void testContextAware_setAndGetContext() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – only the methods we need for the test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public void addInstanceListener(Object listener) {}
            @Override public void removeInstanceListener(Object listener) {}
            @Override public void reset() {}
        };
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());
    }
}

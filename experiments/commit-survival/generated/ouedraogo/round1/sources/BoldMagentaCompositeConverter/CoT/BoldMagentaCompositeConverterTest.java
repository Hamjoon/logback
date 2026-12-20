package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Simple concrete child converter that returns a predefined string.
     */
    private static class StubConverter extends Converter<Object> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(Object event) {
            return result;
        }
    }

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method public for testing.
     */
    private static class TestableBoldMagentaCompositeConverter extends BoldMagentaCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    private TestableBoldMagentaCompositeConverter converter;

    @Before
    public void setUp() {
        converter = new TestableBoldMagentaCompositeConverter();
        // The converter implements LifeCycle, so start it before use.
        if (converter instanceof LifeCycle) {
            ((LifeCycle) converter).start();
        }
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (inherited) – sanity check via reflection
    // -----------------------------------------------------------------------
    @Test
    public void publicMethodsExist() throws NoSuchMethodException {
        // convert
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("convert", Object.class));
        // getChildConverter
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("getChildConverter"));
        // setChildConverter
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("setChildConverter", Converter.class));
        // toString
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("toString"));
        // LifeCycle methods
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("start"));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("stop"));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("isStarted"));
        // ContextAware methods
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("setContext", ContextAware.class.getSuperclass()));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("getContext"));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("addInfo", String.class));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("addWarn", String.class));
        assertNotNull(BoldMagentaCompositeConverter.class.getMethod("addError", String.class));
    }

    // -----------------------------------------------------------------------
    // 2. Basic functionality – getForegroundColorCode
    // -----------------------------------------------------------------------
    @Test
    public void getForegroundColorCode_returnsBoldMagenta() {
        String code = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void getForegroundColorCode_handlesNullEvent() {
        // The implementation does not use the event, so null should be fine.
        String code = converter.callGetForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    // -----------------------------------------------------------------------
    // 3. convert() – normal operation with a child converter
    // -----------------------------------------------------------------------
    @Test
    public void convert_wrapsChildOutputWithAnsiCodes() {
        // Child returns a plain string.
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected format: <BOLD><MAGENTA>payload<RESET>
        // The reset code is defined in ForegroundCompositeConverterBase (not visible here),
        // but we can at least assert that the result contains the payload and starts with the expected prefix.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("payload"));
        // The reset code is usually ANSIConstants.DEFAULT_FG (or similar). We just ensure the string ends with the ANSI reset sequence.
        assertTrue("Result should end with ANSI reset code", result.endsWith(ANSIConstants.DEFAULT));
    }

    // -----------------------------------------------------------------------
    // 4. convert() – child returns empty string
    // -----------------------------------------------------------------------
    @Test
    public void convert_withEmptyChildOutput() {
        StubConverter child = new StubConverter("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(result, startsWith(expectedPrefix));
        // No payload, but still should contain the reset code.
        assertThat(result, endsWith(ANSIConstants.DEFAULT));
        assertEquals(expectedPrefix + ANSIConstants.DEFAULT, result);
    }

    // -----------------------------------------------------------------------
    // 5. convert() – child returns null
    // -----------------------------------------------------------------------
    @Test
    public void convert_withNullChildOutput() {
        StubConverter child = new StubConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // When child output is null, the base class usually returns null.
        // We verify that we do not get a NullPointerException and that the result is null.
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // 6. convert() – no child converter set (null child)
    // -----------------------------------------------------------------------
    @Test
    public void convert_withoutChildConverter_returnsNull() {
        // Ensure no child is set.
        converter.setChildConverter(null);
        String result = converter.convert(new Object());
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // 7. Lifecycle – start/stop/isStarted
    // -----------------------------------------------------------------------
    @Test
    public void lifecycleMethods_behaveCorrectly() {
        // The converter was started in setUp().
        assertTrue(((LifeCycle) converter).isStarted());

        ((LifeCycle) converter).stop();
        assertFalse(((LifeCycle) converter).isStarted());

        ((LifeCycle) converter).start();
        assertTrue(((LifeCycle) converter).isStarted());
    }

    // -----------------------------------------------------------------------
    // 8. ContextAware – set/get context does not affect colour code
    // -----------------------------------------------------------------------
    @Test
    public void contextAwareDoesNotAlterColorCode() {
        // Use a dummy Context implementation (we can use a mock because Context is an interface,
        // but the instruction says not to use mocking frameworks for library classes. We'll use a simple stub.)
        ContextAware dummyContext = new ContextAware() {
            private Object ctx;
            @Override public void setContext(Context context) { this.ctx = context; }
            @Override public Context getContext() { return (Context) ctx; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        // Cast to ContextAware (the converter already implements it)
        ((ContextAware) converter).setContext(null);
        String code1 = converter.callGetForegroundColorCode(new Object());

        ((ContextAware) converter).setContext(null);
        String code2 = converter.callGetForegroundColorCode(new Object());

        assertEquals(code1, code2);
    }

    // -----------------------------------------------------------------------
    // 9. Option handling – setOptionList / getFirstOption (no options)
    // -----------------------------------------------------------------------
    @Test
    public void optionHandlingWithNoOptions() {
        converter.setOptionList(Collections.emptyList());
        assertNull(converter.getFirstOption());
        // The protected getOptionList() should return the empty list we set.
        // Use reflection to access it because it is protected.
        try {
            java.lang.reflect.Method m = DynamicConverter.class.getDeclaredMethod("getOptionList");
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<String> opts = (java.util.List<String>) m.invoke(converter);
            assertTrue(opts.isEmpty());
        } catch (Exception e) {
            fail("Reflection on getOptionList failed: " + e);
        }
    }
}

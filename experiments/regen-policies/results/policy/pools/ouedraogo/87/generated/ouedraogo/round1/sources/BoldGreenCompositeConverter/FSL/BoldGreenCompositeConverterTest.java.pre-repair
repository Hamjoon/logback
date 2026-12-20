package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private static String invokeGetForegroundColorCode(BoldGreenCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = BoldGreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void getForegroundColorCode_returnsBoldGreen() throws Exception {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithBoldGreenAndReset() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // child that simply returns "payload"
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        // start the converter so that LifeCycle semantics are respected
        converter.start();
        assertTrue(converter.isStarted());

        String result = converter.convert(null);

        // Expected prefix and suffix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        String expectedSuffix = "\u001b[0m"; // ANSI reset code – this is the value used by Logback

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("payload"));
    }

    @Test
    public void convert_returnsNullWhenNoChildConverterIsSet() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // No child converter is attached
        converter.setChildConverter(null);
        converter.start();

        assertNull("convert() should return null when there is no child converter", converter.convert(new Object()));
    }

    @Test
    public void convert_handlesEmptyStringFromChild() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // child that returns an empty string
        ConstantConverter child = new ConstantConverter("");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(null);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        String expectedSuffix = "\u001b[0m";

        assertThat(result, is(expectedPrefix + expectedSuffix));
    }

    @Test
    public void lifecycle_startAndStop_behaveAsExpected() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // initially not started
        assertFalse(converter.isStarted());

        // start
        converter.start();
        assertTrue(converter.isStarted());

        // stop
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void toString_containsClassName() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        String s = converter.toString();
        assertNotNull(s);
        assertThat(s, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void setAndGetContext_areDelegatedToParentImplementation() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Use a dummy Context implementation (the library provides a default implementation,
        // but for the purpose of this test a simple stub suffices.)
        ContextAware dummyContext = new ContextAware() {
            private Context ctx;

            @Override public void setContext(Context context) { this.ctx = context; }
            @Override public Context getContext() { return ctx; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        // The converter implements ContextAware, so we can set a context directly.
        Context fakeContext = null; // null is acceptable for this test
        converter.setContext(fakeContext);
        assertNull(converter.getContext());
    }
}

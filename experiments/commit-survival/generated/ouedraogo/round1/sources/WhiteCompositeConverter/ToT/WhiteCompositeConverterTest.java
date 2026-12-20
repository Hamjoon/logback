package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class WhiteCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used as a child for the
     * {@link WhiteCompositeConverter}. It just returns the supplied string
     * (or a constant) when {@code convert(..)} is called.
     */
    private static class EchoConverter extends Converter<String> {
        private final String payload;

        EchoConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            // ignore the event – we only care about the payload
            return payload;
        }
    }

    /**
     * Helper to invoke protected methods via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void getForegroundColorCode_returnsWhiteConstant() throws Exception {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        // The method is protected – use reflection to call it
        String result = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class[]{Object.class}, (Object) null);
        assertEquals(ANSIConstants.WHITE_FG, result);
    }

    @Test
    public void convert_delegatesToChild_andWrapsWithWhiteAnsiCode() throws Exception {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();

        // child that simply returns a known string
        EchoConverter child = new EchoConverter("payload");
        converter.setChildConverter(child);

        // Lifecycle must be started for a real conversion (logback does this)
        converter.start();
        assertTrue(converter.isStarted());

        String result = converter.convert("any-event");
        assertNotNull(result);
        // The result must contain the original payload
        assertTrue(result.contains("payload"));
        // And it must contain the white foreground ANSI code
        assertTrue(result.contains(ANSIConstants.WHITE_FG));
    }

    @Test
    public void convert_withoutChild_returnsNull() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.start();
        String result = converter.convert("event");
        assertNull(result);
    }

    @Test
    public void transform_includesColorCode_andOriginalText() throws Exception {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        // use a dummy child – it is not used by transform directly
        converter.setChildConverter(new EchoConverter("ignored"));

        String transformed = (String) invokeProtected(converter, "transform",
                new Class[]{Object.class, String.class}, "event", "inner-text");

        assertNotNull(transformed);
        // must contain the ANSI colour code for white
        assertTrue(transformed.contains(ANSIConstants.WHITE_FG));
        // must contain the original inner text
        assertTrue(transformed.contains("inner-text"));
    }

    @Test
    public void lifecycle_startStop_isStartedReflectsState() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void optionList_handling_works() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();

        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);

        assertEquals("firstOption", converter.getFirstOption());
        // also verify that the internal list is the same instance we passed
        assertSame(options, invokeProtected(converter, "getOptionList", new Class[]{}));
    }

    @Test
    public void contextAware_setAndGetContext() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        // Using a null context is legal – we just verify the getter returns what we set
        Context dummyContext = null;
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());
    }

    @Test
    public void statusAndInfoLogging_doNotThrow() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        // The following calls are part of the ContextAware contract; they should not
        // throw even when no real Context/Status infrastructure is attached.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
        converter.addInfo("info with ex", new RuntimeException("test"));
        converter.addWarn("warn with ex", new IllegalStateException("test"));
        converter.addError("error with ex", new Exception("test"));
        // No assertions – the test succeeds if no exception is thrown.
    }
}

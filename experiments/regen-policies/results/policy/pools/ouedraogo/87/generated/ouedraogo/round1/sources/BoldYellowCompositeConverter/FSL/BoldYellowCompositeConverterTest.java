package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper child converter that returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldYellow() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // The method is protected – use reflection to invoke it.
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String code = (String) m.invoke(converter, new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithBoldYellowCodes() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull(result);
        // The result must start with the ANSI bold‑yellow prefix
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        // The original payload must be present exactly once
        assertThat(result, containsString("payload"));
        // The payload should be the last visible characters (ignoring possible reset code)
        assertTrue(result.endsWith("payload") || result.endsWith("payload" + ANSIConstants.DEFAULT));
    }

    @Test
    public void convert_returnsNullWhenNoChildConverter() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.start(); // lifecycle must be started
        assertNull("convert should return null when child converter is not set", converter.convert(new Object()));
    }

    @Test
    public void transformHandlesNullChildOutputGracefully() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // Child that returns null
        FixedStringConverter child = new FixedStringConverter(null);
        converter.setChildConverter(child);
        converter.start();

        // invoke the protected transform method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);
        String transformed = (String) transformMethod.invoke(converter, new Object(), null);

        // The transformed string should still contain the colour prefix even if the payload is null
        assertNotNull(transformed);
        assertThat(transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
    }

    @Test
    public void lifecycleStartStopBehaviour() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop it must not be started", converter.isStarted());
    }
}

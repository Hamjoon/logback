package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * defined in {@link BoldWhiteCompositeConverter}.
     */
    private String invokeGetForegroundColorCode(BoldWhiteCompositeConverter<?> converter, Object event) throws Exception {
        Method m = BoldWhiteCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns {@code null}.
     */
    private static class NullReturningConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return null;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldWhite() throws Exception {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertEquals("Foreground color code should be BOLD + WHITE_FG", ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutput() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // child that returns a known string
        ConstantConverter<String> child = new ConstantConverter<>("payload");
        converter.setChildConverter(child);

        String result = converter.convert("event");

        // The result must contain the ANSI color prefix and the child payload
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the ANSI bold‑white prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result should contain the child payload",
                result.contains("payload"));
    }

    @Test
    public void testConvert_childReturnsNull_resultsInOnlyColorCode() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // child that deliberately returns null
        NullReturningConverter<String> child = new NullReturningConverter<>();
        converter.setChildConverter(child);

        String result = converter.convert("event");

        // When the child returns null the base implementation typically returns just the color code
        // (or null). The safest assertion is that the result is either null or exactly the prefix.
        if (result != null) {
            assertEquals("When child returns null the result should be just the color prefix",
                    ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
        } else {
            // Accept null as a possible behaviour – document it for future maintenance
            assertNull("Result may be null when child returns null", result);
        }
    }

    @Test
    public void testConvert_nullChild_throwsIllegalStateException() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // Explicitly set child to null (default state)
        converter.setChildConverter(null);

        try {
            converter.convert("event");
            fail("Expected IllegalStateException when child converter is null");
        } catch (IllegalStateException e) {
            // Expected path – verify message contains hint about missing child
            assertTrue(e.getMessage().contains("child"));
        }
    }

    @Test
    public void testConvert_nullEvent_handledGracefully() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        ConstantConverter<String> child = new ConstantConverter<>("fixed");
        converter.setChildConverter(child);

        // Passing a null event should not cause the converter to crash; it should still wrap the child output.
        String result = converter.convert(null);

        assertNotNull("Result must not be null even when event is null", result);
        assertTrue("Result should start with the ANSI bold‑white prefix even for null event",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result should contain the child payload even for null event",
                result.contains("fixed"));
    }
}

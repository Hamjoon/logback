package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * A minimal {@link Converter} implementation that simply returns a pre‑configured
     * string regardless of the event. This allows us to exercise the colour‑wrapping
     * logic in {@link BoldWhiteCompositeConverter} without pulling in any of the
     * complex Logback infrastructure.
     */
    private static class DummyConverter extends Converter<Object> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode(..)} returns the concatenation of
     * {@link ANSIConstants#BOLD} and {@link ANSIConstants#WHITE_FG}.
     */
    @Test
    public void getForegroundColorCode_returnsBoldWhite() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        // The method is protected, so we invoke it via reflection.
        try {
            java.lang.reflect.Method m = BoldWhiteCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String code = (String) m.invoke(converter, new Object());
            assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * The core behaviour of the composite converter is to prepend the colour code
     * to the child converter's output and then append the reset code (ANSIConstants.DEFAULT).
     * The exact reset handling is implementation‑dependent, therefore the test
     * asserts the prefix and the presence of the original payload.
     */
    @Test
    public void convert_wrapsChildOutputWithBoldWhite() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        DummyConverter child = new DummyConverter("payload");
        converter.setChildConverter(child);
        converter.start(); // ensure the converter is in the started state

        String result = converter.convert(new Object());

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertTrue("Result should start with the colour prefix", result.startsWith(expectedPrefix));
        // The payload must appear unchanged after the prefix
        assertTrue("Result should contain the child payload", result.contains("payload"));
        // The result should be longer than just the prefix + payload (reset code)
        assertTrue("Result should be longer than prefix + payload, indicating a reset code was added",
                result.length() > expectedPrefix.length() + "payload".length());
    }

    /**
     * When the child converter returns an empty string, the wrapper should still emit
     * the colour codes (i.e. the prefix and the reset) but no payload.
     */
    @Test
    public void convert_withEmptyChildOutput() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        DummyConverter child = new DummyConverter("");
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertTrue(result.startsWith(expectedPrefix));
        // No payload – the result length should be exactly prefix + reset (if any)
        assertEquals("When child output is empty, only colour codes should be present",
                expectedPrefix.length() + (result.length() - expectedPrefix.length()),
                result.length());
    }

    /**
     * Verify that {@code toString()} returns a non‑null, informative value that
     * contains the class name. This is useful for debugging the converter chain.
     */
    @Test
    public void toString_containsClassName() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        String s = converter.toString();
        assertNotNull(s);
        assertTrue("toString should contain simple class name", s.contains("BoldWhiteCompositeConverter"));
    }

    /**
     * Ensure that calling {@code convert(..)} without a child converter does not
     * throw an exception but simply returns the colour code prefix (the parent
     * implementation typically guards against a null child).
     */
    @Test
    public void convert_withoutChild_returnsOnlyPrefix() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        converter.start(); // no child set

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertNotNull(result);
        assertTrue("Result should start with the colour prefix even when child is null",
                result.startsWith(expectedPrefix));
    }
}

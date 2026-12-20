package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should delegate to the newer {@code setOutputPatternAsHeader(boolean)} logic,
 * i.e. it must set the internal {@code outputPatternAsHeader} flag accordingly.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SDTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase} so that we can
     * instantiate it and inspect its internal state.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() { /* no-op for test */ }

        @Override
        public void stop() { /* no-op for test */ }

        @Override
        public Layout<Object> getLayout() { return null; }
    }

    /**
     * Helper that reads the private {@code outputPatternAsHeader} field via reflection.
     */
    private static boolean getOutputPatternAsHeader(PatternLayoutEncoderBase<?> encoder) throws Exception {
        Field f = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        f.setAccessible(true);
        return (Boolean) f.get(encoder);
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        TestEncoder encoder = new TestEncoder();

        // default value should be false
        assertFalse("Default outputPatternAsHeader should be false", getOutputPatternAsHeader(encoder));

        // set to true via the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("outputPatternAsHeader should be true after setOutputPatternAsPresentationHeader(true)",
                getOutputPatternAsHeader(encoder));

        // set back to false via the same method
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsHeader should be false after setOutputPatternAsPresentationHeader(false)",
                getOutputPatternAsHeader(encoder));
    }
}

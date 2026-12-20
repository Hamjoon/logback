package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBDTest {

    /**
     * Concrete subclass of {@link PatternLayoutEncoderBase} that does **not** try to
     * override {@code createLayout()} (the method is {@code final} in the real class).
     * The required {@link Layout} is supplied manually via {@code setLayout(...)}.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        // No overriding of createLayout – we will inject a mock layout directly.
    }

    /**
     * Helper that reads the private {@code outputPatternAsHeader} field via reflection.
     */
    private static boolean getOutputPatternAsHeader(PatternLayoutEncoderBase<?> encoder) throws Exception {
        Field f = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        f.setAccessible(true);
        return (boolean) f.get(encoder);
    }

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // Inject a dummy layout – its behaviour is irrelevant for this test.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // By default the flag should be false.
        assertFalse("Default outputPatternAsHeader should be false",
                getOutputPatternAsHeader(encoder));

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true",
                getOutputPatternAsHeader(encoder));

        // Set back to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false",
                getOutputPatternAsHeader(encoder));
    }
}

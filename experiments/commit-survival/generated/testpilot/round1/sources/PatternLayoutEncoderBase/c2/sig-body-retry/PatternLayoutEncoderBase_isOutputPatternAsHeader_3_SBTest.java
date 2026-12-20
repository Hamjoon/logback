package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_SBTest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * that supplies a dummy {@link PatternLayoutBase}. This allows us to
     * instantiate the abstract class and exercise the {@code isOutputPatternAsHeader}
     * getter / setter logic without pulling in the full Logback infrastructure.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        protected PatternLayoutBase<Object> createPatternLayout() {
            // Use the concrete PatternLayout implementation which already provides
            // the required getDefaultConverterMap() method.
            return new PatternLayout<Object>() {
                @Override
                public String doLayout(Object event) {
                    // No real formatting needed for this test.
                    return "";
                }
            };
        }
    }

    @Test
    public void testIsOutputPatternAsHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // Default value should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter", encoder.isOutputPatternAsHeader());

        // Set back to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting", encoder.isOutputPatternAsHeader());
    }
}

package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SDTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // No-op for this test
            }

            @Override
            public void stop() {
                // No-op for this test
            }

            @Override
            public Layout<Object> getLayout() {
                // Not needed for this test
                return null;
            }
        };

        // By default the flag should be false
        assertThat("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader(), is(false));

        // Set the flag to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertThat("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader(), is(true));

        // Set the flag back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertThat("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader(), is(false));
    }
}

package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            // No additional implementation required for this test.
        };

        // By default the flag should be false.
        assertThat("Default outputPatternAsHeader should be false",
                encoder.isOutputPatternAsHeader(), Matchers.is(false));

        // Enable the flag via the public setter.
        encoder.setOutputPatternAsHeader(true);

        // The getter should now reflect the new value.
        assertThat("After setting, outputPatternAsHeader should be true",
                encoder.isOutputPatternAsHeader(), Matchers.is(true));
    }
}

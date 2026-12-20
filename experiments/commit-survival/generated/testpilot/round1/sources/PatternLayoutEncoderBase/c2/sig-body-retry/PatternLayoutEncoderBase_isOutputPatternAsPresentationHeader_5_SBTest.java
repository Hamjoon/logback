package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_SBTest {

    /**
     * Verifies that the default value of {@code outputPatternAsHeader} is {@code false}
     * and that it can be changed via the corresponding setter.
     */
    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase.
        // The generic type parameter of PatternLayoutEncoderBase is the type of the
        // logging event (e.g., String in this simple test), not the Layout itself.
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<String>() {
            @Override
            public Layout<String> getLayout() {
                // For this test the layout is irrelevant, so we return null.
                return null;
            }
        };

        // By default the flag should be false.
        assertThat("Default outputPatternAsHeader should be false",
                encoder.isOutputPatternAsPresentationHeader(), is(false));

        // Change the flag to true using the public setter.
        encoder.setOutputPatternAsHeader(true);

        // Now the getter should reflect the new value.
        assertThat("After setting, outputPatternAsHeader should be true",
                encoder.isOutputPatternAsPresentationHeader(), is(true));
    }
}

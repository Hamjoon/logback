package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The test verifies that:
 * <ul>
 *   <li>A deprecation warning is emitted via {@code addWarn}.</li>
 *   <li>The internal {@code outputPatternAsHeader} flag is updated accordingly.</li>
 * </ul>
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBTest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // --------------------------------------------------------------------
        // Create a concrete subclass of the abstract PatternLayoutEncoderBase.
        // We override addWarn to capture the warning message.
        // --------------------------------------------------------------------
        class TestEncoder extends PatternLayoutEncoderBase<Object> {
            String warnedMessage;

            @Override
            protected void addWarn(String msg) {
                this.warnedMessage = msg;
            }

            // start() is abstract in the superclass; a no‑op implementation is enough.
            @Override
            public void start() {
                // no‑op for testing
            }
        }

        // --------------------------------------------------------------------
        // Instantiate the test encoder and provide a dummy layout (required for
        // the superclass to be in a consistent state).
        // --------------------------------------------------------------------
        TestEncoder encoder = new TestEncoder();
        encoder.setLayout(Mockito.mock(Layout.class));

        // Initially the flag must be false (default value).
        assertFalse("outputPatternAsHeader should start as false", encoder.outputPatternAsHeader);

        // --------------------------------------------------------------------
        // Invoke the deprecated method with 'true' and verify side‑effects.
        // --------------------------------------------------------------------
        encoder.setOutputPatternAsPresentationHeader(true);

        // The internal flag must now reflect the supplied value.
        assertTrue("outputPatternAsHeader should be true after setter", encoder.outputPatternAsHeader);

        // A deprecation warning must have been emitted.
        assertNotNull("A warning message should have been captured", encoder.warnedMessage);
        assertThat("Warning should mention deprecation of the property",
                encoder.warnedMessage,
                Matchers.containsString("[outputPatternAsPresentationHeader] property is deprecated"));
    }
}

package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link PatternLayoutEncoderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code pattern} property.</li>
 *   <li>Getter / setter for the {@code outputPatternAsHeader} flag.</li>
 *   <li>Deprecated {@code setOutputPatternAsPresentationHeader} method – it must set the flag
 *       and log a warning.</li>
 *   <li>The overridden {@code setLayout} method – it must throw {@link UnsupportedOperationException}.</li>
 * </ul>
 *
 * No external Logback components are required – we use the concrete class
 * {@code PatternLayoutEncoderBase<String>} directly and rely on Mockito spies
 * to verify that the warning is emitted.
 */
public class PatternLayoutEncoderBaseTest {

    /**
     * Simple helper to create a fresh encoder instance for each test.
     */
    private PatternLayoutEncoderBase<String> createEncoder() {
        return new PatternLayoutEncoderBase<>();
    }

    @Test
    public void testPatternGetterAndSetter() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // default is null
        assertNull("Pattern should be null before being set", encoder.getPattern());

        // set a non‑null pattern
        String pattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Pattern getter must return the value set via setter", pattern, encoder.getPattern());

        // set null again – should be allowed
        encoder.setPattern(null);
        assertNull("Pattern should be null after setting null", encoder.getPattern());
    }

    @Test
    public void testOutputPatternAsHeaderFlag() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // default value – per class comment it is false
        assertFalse("Default outputPatternAsHeader must be false", encoder.isOutputPatternAsHeader());

        // toggle to true
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag must be true after setter is called with true", encoder.isOutputPatternAsHeader());

        // toggle back to false
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag must be false after setter is called with false", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testIsOutputPatternAsPresentationHeaderMirrorsFlag() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // both getters should reflect the same internal field
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testDeprecatedPresentationHeaderMethodEmitsWarningAndSetsFlag() {
        // Use a Mockito spy so that we can verify the protected warning method call.
        PatternLayoutEncoderBase<String> realEncoder = createEncoder();
        PatternLayoutEncoderBase<String> encoderSpy = Mockito.spy(realEncoder);

        // Call the deprecated method with true
        encoderSpy.setOutputPatternAsPresentationHeader(true);

        // Verify that a warning was logged with the exact expected message.
        Mockito.verify(encoderSpy).addWarn("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.");

        // The internal flag must now be true.
        assertTrue("Deprecated setter must set the same flag as the regular setter", encoderSpy.isOutputPatternAsHeader());

        // Call again with false and verify warning again.
        encoderSpy.setOutputPatternAsPresentationHeader(false);
        Mockito.verify(encoderSpy, Mockito.times(2)).addWarn(Mockito.anyString());
        assertFalse("Flag must reflect the last value supplied to the deprecated setter", encoderSpy.isOutputPatternAsHeader());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // The overridden setLayout must reject any attempt to set a layout.
        encoder.setLayout(null);
    }

    @Test
    public void testSetLayoutExceptionMessageContainsClassName() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        try {
            encoder.setLayout(null);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            assertThat("Exception message must contain the class name",
                    ex.getMessage(), containsString(PatternLayoutEncoderBase.class.getName()));
        }
    }
}

package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should:
 * <ul>
 *   <li>log a deprecation warning via {@code addWarn}</li>
 *   <li>set the {@code outputPatternAsHeader} flag accordingly</li>
 * </ul>
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBDTest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Create a minimal concrete subclass of the abstract base class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                return null; // layout is irrelevant for this test
            }
        };

        // Spy on the instance so we can verify protected method calls.
        PatternLayoutEncoderBase<Object> spyEncoder = Mockito.spy(encoder);

        // Invoke the deprecated method.
        spyEncoder.setOutputPatternAsPresentationHeader(true);

        // Verify that a deprecation warning was emitted.
        Mockito.verify(spyEncoder).addWarn(Mockito.contains("[outputPatternAsPresentationHeader] property is deprecated"));

        // Verify that the internal flag was set to the supplied value.
        assertTrue("outputPatternAsHeader should be true after calling the setter", spyEncoder.outputPatternAsHeader);
    }
}

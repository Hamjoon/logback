package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setPattern_2_STest {

    @Test
    public void testSetPattern() {
        // Create a concrete instance of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<PatternLayout> encoder = new PatternLayoutEncoderBase<PatternLayout>() {
            // No additional implementation needed for this test
        };

        // Prepare a real PatternLayout instance and attach it to the encoder
        PatternLayout layout = new PatternLayout();
        encoder.setLayout(layout);

        // Define a pattern and invoke the method under test
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);

        // Verify that the pattern was correctly propagated to the underlying layout
        assertEquals("The layout should receive the pattern set via the encoder",
                     expectedPattern, layout.getPattern());
    }
}

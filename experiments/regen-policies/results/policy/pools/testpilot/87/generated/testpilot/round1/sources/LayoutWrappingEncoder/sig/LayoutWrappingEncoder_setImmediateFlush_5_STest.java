package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.encoder.LayoutWrappingEncoder
// public void setImmediateFlush(boolean immediateFlush)
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    @Test
    public void testSetImmediateFlush() {
        // Arrange: create a LayoutWrappingEncoder for String events.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // The default value of immediateFlush should be true (as defined in EncoderBase).
        assertTrue("Default immediateFlush should be true", encoder.isImmediateFlush());

        // Act: set immediateFlush to false.
        encoder.setImmediateFlush(false);

        // Assert: the getter reflects the new value.
        assertFalse("immediateFlush should be false after setting to false", encoder.isImmediateFlush());

        // Act again: set immediateFlush back to true.
        encoder.setImmediateFlush(true);

        // Assert: the getter reflects true again.
        assertTrue("immediateFlush should be true after setting to true", encoder.isImmediateFlush());
    }
}

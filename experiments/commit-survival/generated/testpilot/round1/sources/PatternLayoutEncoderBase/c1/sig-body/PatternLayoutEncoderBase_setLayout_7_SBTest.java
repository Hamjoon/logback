package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PatternLayoutEncoderBase_setLayout_7_SBTest {

    @Test
    public void testSetLayout() {
        // Create a concrete instance of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        // Mock a Layout instance
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Verify that setLayout throws the expected UnsupportedOperationException
        try {
            encoder.setLayout(mockLayout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            String expectedMessage = "one cannot set the layout of " + encoder.getClass().getName();
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}

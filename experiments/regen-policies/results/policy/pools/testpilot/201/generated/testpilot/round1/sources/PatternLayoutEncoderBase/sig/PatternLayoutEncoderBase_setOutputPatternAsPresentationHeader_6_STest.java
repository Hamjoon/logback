package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Mock a Layout that returns a known presentation header
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        byte[] expectedHeader = "myHeader".getBytes();
        Mockito.when(mockLayout.getPresentationHeader()).thenReturn(expectedHeader);

        // Encoder with flag set to true should expose the layout's header
        PatternLayoutEncoderBase<Object> encoderTrue = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> createLayout() {
                return mockLayout;
            }
        };
        encoderTrue.setOutputPatternAsPresentationHeader(true);
        encoderTrue.start();
        assertArrayEquals(
                "When the flag is true the encoder should return the layout header",
                expectedHeader,
                encoderTrue.getPresentationHeader()
        );

        // Encoder with flag set to false should return null for the presentation header
        PatternLayoutEncoderBase<Object> encoderFalse = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> createLayout() {
                return mockLayout;
            }
        };
        encoderFalse.setOutputPatternAsPresentationHeader(false);
        encoderFalse.start();
        assertNull(
                "When the flag is false the encoder should not expose a presentation header",
                encoderFalse.getPresentationHeader()
        );
    }
}

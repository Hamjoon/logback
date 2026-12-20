package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Mock a Layout that returns a known presentation header (as a String)
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        String headerString = "myHeader";
        Mockito.when(mockLayout.getPresentationHeader()).thenReturn(headerString);

        // Encoder with flag set to true should expose the layout's header
        PatternLayoutEncoderBase<Object> encoderTrue = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> createLayout() {
                return mockLayout;
            }
        };
        encoderTrue.setCharset(StandardCharsets.UTF_8);
        encoderTrue.setOutputPatternAsPresentationHeader(true);
        encoderTrue.start();

        byte[] expectedHeader = headerString.getBytes(StandardCharsets.UTF_8);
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
        encoderFalse.setCharset(StandardCharsets.UTF_8);
        encoderFalse.setOutputPatternAsPresentationHeader(false);
        encoderFalse.start();

        assertNull(
                "When the flag is false the encoder should not expose a presentation header",
                encoderFalse.getPresentationHeader()
        );
    }
}

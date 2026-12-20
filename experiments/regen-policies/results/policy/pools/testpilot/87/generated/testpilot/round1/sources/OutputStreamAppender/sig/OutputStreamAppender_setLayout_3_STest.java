package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link OutputStreamAppender#setLayout(Layout)}.
 */
public class OutputStreamAppender_setLayout_3_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create an appender and a mock layout
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout on the appender
        appender.setLayout(mockLayout);

        // Assert: the layout field is stored
        assertSame("Layout should be stored in the appender", mockLayout, appender.getLayout());

        // Assert: an encoder of type LayoutWrappingEncoder is created
        Encoder<String> encoder = appender.getEncoder();
        assertNotNull("Encoder should not be null after setting a layout", encoder);
        assertThat("Encoder should be a LayoutWrappingEncoder", encoder,
                Matchers.instanceOf(LayoutWrappingEncoder.class));

        // Cast to LayoutWrappingEncoder to inspect its layout
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) encoder;
        assertSame("LayoutWrappingEncoder should wrap the same layout", mockLayout, lwe.getLayout());
    }
}

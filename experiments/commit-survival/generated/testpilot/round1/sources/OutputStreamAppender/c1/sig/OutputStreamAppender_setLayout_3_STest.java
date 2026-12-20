package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#setLayout(Layout)}.
 */
public class OutputStreamAppender_setLayout_3_STest {

    @Test
    public void testSetLayout() {
        // Create the appender under test
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // --------------------------------------------------------------------
        // 1. Verify behaviour when a non‑null layout is supplied
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        // set the layout
        appender.setLayout(mockLayout);

        // The layout should be stored inside the appender
        assertSame("Layout should be stored", mockLayout, appender.getLayout());

        // An encoder must have been created automatically
        Encoder<String> encoder = appender.getEncoder();
        assertNotNull("Encoder should be created when layout is non‑null", encoder);
        assertThat("Encoder should be a LayoutWrappingEncoder",
                encoder, instanceOf(LayoutWrappingEncoder.class));

        // The encoder must wrap the same layout instance
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) encoder;
        assertSame("LayoutWrappingEncoder must contain the supplied layout",
                mockLayout, lwe.getLayout());

        // --------------------------------------------------------------------
        // 2. Verify behaviour when a null layout is supplied (reset)
        // --------------------------------------------------------------------
        appender.setLayout(null);

        // Layout reference must be cleared
        assertNull("Layout should be cleared when null is supplied", appender.getLayout());

        // Encoder must also be cleared
        assertNull("Encoder should be cleared when layout is set to null", appender.getEncoder());
    }
}

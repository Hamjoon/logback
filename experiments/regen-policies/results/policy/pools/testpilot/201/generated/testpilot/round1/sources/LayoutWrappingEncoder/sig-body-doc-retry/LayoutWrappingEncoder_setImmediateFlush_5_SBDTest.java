package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_SBDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Capture warnings emitted by the encoder
        final List<String> warnings = new ArrayList<>();

        // Create a concrete encoder that overrides addWarn to collect messages
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<String>() {
            @Override
            public void addWarn(String msg) {
                warnings.add(msg);
            }
        };

        // Provide a dummy layout (the encoder requires a layout to be set)
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // The default value is true; set it to false and verify behaviour
        encoder.setImmediateFlush(false);

        // Verify that the internal flag has been updated via reflection
        Field immediateFlushField = EncoderBase.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        boolean immediateFlushValue = (Boolean) immediateFlushField.get(encoder);
        assertFalse("immediateFlush should be false after setter", immediateFlushValue);

        // Verify that the expected warnings have been issued
        assertThat("Two warnings should be emitted", warnings, Matchers.hasSize(2));
        assertThat("First warning should mention immediateFlush property",
                warnings.get(0), Matchers.containsString("immediateFlush"));
        assertThat("Second warning should advise moving the property to the appender",
                warnings.get(1), Matchers.containsString("enclosing appender"));
    }
}

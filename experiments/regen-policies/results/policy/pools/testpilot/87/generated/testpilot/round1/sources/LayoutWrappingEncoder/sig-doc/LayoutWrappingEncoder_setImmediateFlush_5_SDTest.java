package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout – the encoder needs a layout but its behaviour is irrelevant for this test
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Mock an OutputStreamAppender and inject it into the encoder via reflection
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = (OutputStreamAppender<String>) Mockito.mock(OutputStreamAppender.class);
        Field appenderField = LayoutWrappingEncoder.class.getDeclaredField("appender");
        appenderField.setAccessible(true);
        appenderField.set(encoder, mockAppender);

        // Verify default state (immediateFlush should be true)
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        assertTrue((Boolean) immediateFlushField.get(encoder));

        // Call the method under test
        encoder.setImmediateFlush(false);

        // 1. The encoder's own immediateFlush flag must be updated
        assertFalse((Boolean) immediateFlushField.get(encoder));

        // 2. The encoder must propagate the setting to the attached appender
        verify(mockAppender, times(1)).setImmediateFlush(false);
    }
}

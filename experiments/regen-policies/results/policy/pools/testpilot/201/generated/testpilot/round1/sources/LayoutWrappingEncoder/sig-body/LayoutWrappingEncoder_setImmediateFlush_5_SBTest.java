package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SBTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create a spy of the encoder so we can verify protected addWarn calls
        LayoutWrappingEncoder<Object> encoder = Mockito.spy(new LayoutWrappingEncoder<>());

        // A layout is required for the encoder to be in a usable state, but it is not
        // relevant for the immediateFlush test, so we provide a simple mock.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Invoke the method under test
        encoder.setImmediateFlush(false);

        // Verify that the two expected warning messages were emitted
        Mockito.verify(encoder).addWarn(
                "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        Mockito.verify(encoder).addWarn(
                "Please move \"immediateFlush\" property into the enclosing appender.");

        // Verify that the internal immediateFlush flag was actually updated
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        boolean immediateFlushValue = (Boolean) immediateFlushField.get(encoder);
        assertFalse("immediateFlush should be false after setImmediateFlush(false)", immediateFlushValue);
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SBTest {

    @Test
    public void testSetImmediateFlush() {
        // Create a real encoder instance and spy on it to capture addWarn calls
        LayoutWrappingEncoder<String> realEncoder = new LayoutWrappingEncoder<>();

        // A dummy layout is required for the encoder to be considered "started"
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        realEncoder.setLayout(mockLayout);

        // Spy after layout is set (so that the spy sees the same internal state)
        LayoutWrappingEncoder<String> encoder = Mockito.spy(realEncoder);

        // Pre‑condition: default immediateFlush should be true
        // The method name differs between Logback versions; use getImmediateFlush if isImmediateFlush is unavailable.
        // Here we use getImmediateFlush which is present in the version under test.
        assertTrue("Default immediateFlush should be true", encoder.getImmediateFlush());

        // Invoke the method under test
        encoder.setImmediateFlush(false);

        // Verify that the immediateFlush flag was updated
        assertFalse("immediateFlush should be set to false", encoder.getImmediateFlush());

        // Verify that the expected warnings were emitted exactly once each
        verify(encoder, times(1)).addWarn(
                "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoder, times(1)).addWarn(
                "Please move \"immediateFlush\" property into the enclosing appender.");

        // Ensure no other warnings were added
        verify(encoder, times(2)).addWarn(anyString());
    }
}

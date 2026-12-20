package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SBTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Arrange: create a real encoder and spy on it to capture addWarn calls
        LayoutWrappingEncoder<String> realEncoder = new LayoutWrappingEncoder<>();
        // a dummy layout is required for the encoder to be in a usable state
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        realEncoder.setLayout(dummyLayout);
        LayoutWrappingEncoder<String> encoder = Mockito.spy(realEncoder);

        // Act: invoke the method under test
        encoder.setImmediateFlush(false);

        // Assert: verify that the two expected warnings were logged
        Mockito.verify(encoder).addWarn(
                "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        Mockito.verify(encoder).addWarn(
                "Please move \"immediateFlush\" property into the enclosing appender.");

        // Assert: the internal immediateFlush flag must now be false
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        boolean flagValue = (boolean) immediateFlushField.get(encoder);
        assertThat(flagValue, is(false));
    }
}

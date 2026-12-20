package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SBDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Arrange: create a real encoder and spy on it to capture warning messages
        LayoutWrappingEncoder<String> realEncoder = new LayoutWrappingEncoder<>();
        // a dummy layout is required for the encoder to be in a usable state
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        realEncoder.setLayout(dummyLayout);

        LayoutWrappingEncoder<String> encoder = Mockito.spy(realEncoder);

        // Act: invoke the method under test
        encoder.setImmediateFlush(false);

        // Assert 1: the internal flag must be updated
        Field immediateFlushField = LayoutWrappingEncoder.class.getSuperclass()
                .getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        boolean flagValue = (boolean) immediateFlushField.get(encoder);
        assertThat("immediateFlush flag should reflect the value passed to setImmediateFlush",
                flagValue, is(false));

        // Assert 2: two warning messages must have been emitted
        Mockito.verify(encoder, Mockito.times(2)).addWarn(Mockito.anyString());

        // Capture the exact warning strings to ensure they contain the expected text
        Mockito.verify(encoder).addWarn(
                Mockito.matches("As of version 1\\.2\\.0 \"immediateFlush\" property should be set within the enclosing Appender\\."));
        Mockito.verify(encoder).addWarn(
                Mockito.matches("Please move \"immediateFlush\" property into the enclosing appender\\."));
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SBDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create a spy so we can verify that the warning messages are emitted
        LayoutWrappingEncoder<Object> encoder = Mockito.spy(new LayoutWrappingEncoder<>());

        // Verify the default value (as per Javadoc it is true)
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        assertTrue("Default immediateFlush should be true", (Boolean) immediateFlushField.get(encoder));

        // Invoke the method under test
        encoder.setImmediateFlush(false);

        // Verify that the two deprecation warnings are logged
        Mockito.verify(encoder).addWarn(
                "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        Mockito.verify(encoder).addWarn(
                "Please move \"immediateFlush\" property into the enclosing appender.");

        // Verify that the internal flag has been updated
        boolean updatedValue = (Boolean) immediateFlushField.get(encoder);
        assertFalse("immediateFlush should be updated to false", updatedValue);
    }
}

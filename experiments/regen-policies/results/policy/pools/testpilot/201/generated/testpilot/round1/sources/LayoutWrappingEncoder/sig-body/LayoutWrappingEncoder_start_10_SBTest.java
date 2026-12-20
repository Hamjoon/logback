package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.contains;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#start()}.
 */
public class LayoutWrappingEncoder_start_10_SBTest {

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // 1) immediateFlush set, parent is an OutputStreamAppender
        // ------------------------------------------------------------
        LayoutWrappingEncoder<String> encoderWithAppender = new LayoutWrappingEncoder<>();
        encoderWithAppender.setImmediateFlush(true);
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = (OutputStreamAppender<String>) Mockito.mock(OutputStreamAppender.class);
        encoderWithAppender.setParent(mockAppender);

        encoderWithAppender.start();

        assertTrue("Encoder should be marked as started", encoderWithAppender.isStarted());
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(true);

        // ------------------------------------------------------------
        // 2) immediateFlush set, parent is NOT an OutputStreamAppender
        //    (we use a generic ContextAware mock)
        // ------------------------------------------------------------
        LayoutWrappingEncoder<String> encoderWithWrongParent = Mockito.spy(new LayoutWrappingEncoder<>());
        encoderWithWrongParent.setImmediateFlush(true);

        // Use reflection to inject a ContextAware that is NOT an OutputStreamAppender
        ContextAware mockWrongParent = Mockito.mock(ContextAware.class);
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(encoderWithWrongParent, mockWrongParent);

        encoderWithWrongParent.start();

        assertTrue("Encoder should be marked as started even when parent is wrong type", encoderWithWrongParent.isStarted());
        // Verify that an error was logged because the parent could not be cast
        Mockito.verify(encoderWithWrongParent, Mockito.times(1))
               .addError(contains("Could not set the \"immediateFlush\" property"));
    }
}

package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // -----------------------------------------------------------------
        // Arrange – create an attachable and two mock appenders
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        int invokedCount = attachable.appendLoopOnAppenders("test-message");

        // -----------------------------------------------------------------
        // Assert – verify that each appender received exactly one call
        // -----------------------------------------------------------------
        assertEquals("The method should report the number of invoked appenders", 2, invokedCount);
        Mockito.verify(appender1).doAppend("test-message");
        Mockito.verify(appender2).doAppend("test-message");
        Mockito.verifyNoMoreInteractions(appender1, appender2);

        // -----------------------------------------------------------------
        // Additional check – an attachable with no appenders returns 0
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders("any");
        assertEquals("When no appenders are attached the count must be zero", 0, emptyCount);
    }
}

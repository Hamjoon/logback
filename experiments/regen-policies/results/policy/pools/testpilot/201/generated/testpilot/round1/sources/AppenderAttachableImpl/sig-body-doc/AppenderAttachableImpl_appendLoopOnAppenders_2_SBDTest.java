package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBDTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // -----------------------------------------------------------------
        // Scenario 1: No appenders attached – method should return 0 and do
        // nothing else.
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders("nothing");
        assertEquals("When no appenders are attached the returned count must be 0", 0, emptyCount);

        // -----------------------------------------------------------------
        // Scenario 2: Two appenders attached – each must receive exactly one
        // call to doAppend and the method must return the number of appenders.
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        String event = "test-event";
        int count = attachable.appendLoopOnAppenders(event);

        // Verify the returned size matches the number of attached appenders.
        assertEquals("Returned count should equal number of attached appenders", 2, count);

        // Verify each appender received exactly one call with the correct event.
        Mockito.verify(appender1, Mockito.times(1)).doAppend(event);
        Mockito.verify(appender2, Mockito.times(1)).doAppend(event);
    }
}

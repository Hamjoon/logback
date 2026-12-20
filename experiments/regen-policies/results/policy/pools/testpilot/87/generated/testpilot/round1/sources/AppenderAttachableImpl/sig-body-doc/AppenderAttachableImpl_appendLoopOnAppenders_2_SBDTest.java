package ch.qos.logback.core.spi;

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
        // Scenario 1: two attached appenders – verify that each receives the
        // event and that the returned count equals the number of appenders.
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        String event = "test-event-1";
        int count = attachable.appendLoopOnAppenders(event);

        assertEquals("appendLoopOnAppenders should return the number of attached appenders", 2, count);
        Mockito.verify(appender1).doAppend(event);
        Mockito.verify(appender2).doAppend(event);

        // -----------------------------------------------------------------
        // Scenario 2: no attached appenders – verify that the method returns 0
        // and does not throw.
        // -----------------------------------------------------------------
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders(event);
        assertEquals("appendLoopOnAppenders should return 0 when no appenders are attached", 0, emptyCount);
    }
}

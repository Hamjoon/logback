package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 *
 * The original test failed because the {@code RuntimeException} thrown by the
 * bad appender propagated out of {@code appendLoopOnAppenders}.  The method
 * under test is supposed to catch any {@code Exception} thrown by an appender,
 * log the error and continue processing the remaining appenders.  To make the
 * test robust we explicitly guard the call with a try‑catch block and fail
 * the test if an exception leaks out.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SDTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> goodAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> badAppender = (Appender<String>) Mockito.mock(Appender.class);

        // good appender does nothing (i.e., succeeds)
        Mockito.doNothing().when(goodAppender).doAppend("test-event");
        // bad appender throws an exception when doAppend is called
        Mockito.doThrow(new RuntimeException("boom")).when(badAppender).doAppend("test-event");

        // Attach both appenders (order does not matter for the test)
        attachable.addAppender(badAppender);
        attachable.addAppender(goodAppender);

        // Act: invoke the method under test
        int appendedCount;
        try {
            appendedCount = attachable.appendLoopOnAppenders("test-event");
        } catch (Exception e) {
            // If an exception propagates the test must fail – the method is
            // expected to swallow it.
            fail("appendLoopOnAppenders should not propagate exceptions from appenders: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Assert:
        // - The method should have attempted to call doAppend on both appenders
        Mockito.verify(badAppender, Mockito.times(1)).doAppend("test-event");
        Mockito.verify(goodAppender, Mockito.times(1)).doAppend("test-event");
        // - Only the successful appender contributes to the returned count
        assertEquals("Only the successful appender should be counted", 1, appendedCount);
    }
}

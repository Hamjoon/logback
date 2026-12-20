package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: invoke the method under test
        String event = "sample-event";
        int result = attachable.appendLoopOnAppenders(event);

        // Assert: each appender received exactly one call with the event
        Mockito.verify(appender1, Mockito.times(1)).doAppend(event);
        Mockito.verify(appender2, Mockito.times(1)).doAppend(event);
        // The method should return the number of appenders it processed
        assertThat(result, is(2));

        // Additional check: when no appenders are attached the method returns 0
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyResult = emptyAttachable.appendLoopOnAppenders(event);
        assertThat(emptyResult, is(0));
    }
}

package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBDTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        String event = "test-event";

        // Act: invoke the method under test
        int processedCount = attachable.appendLoopOnAppenders(event);

        // Assert: each appender received exactly one doAppend call
        Mockito.verify(appender1, Mockito.times(1)).doAppend(event);
        Mockito.verify(appender2, Mockito.times(1)).doAppend(event);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(appender1, appender2);

        // The returned count should equal the number of attached appenders
        assertThat(processedCount, is(2));
    }
}

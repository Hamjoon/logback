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

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        String testEvent = "testEvent";

        // Act: invoke the method under test
        int processedCount = attachable.appendLoopOnAppenders(testEvent);

        // Assert: the method should have returned the number of attached appenders
        assertThat(processedCount, is(2));

        // Verify that each appender received exactly one call with the correct event
        Mockito.verify(appender1, Mockito.times(1)).doAppend(testEvent);
        Mockito.verify(appender2, Mockito.times(1)).doAppend(testEvent);

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(appender1, appender2);
    }
}

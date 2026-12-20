package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.Appender;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_17_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the attachable behaviour for this test.
        }
    }

    @Test
    public void testIteratorForAppenders() {
        // Arrange: create the async appender and two mock appenders.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // The async appender must be started so that its internal structures are fully initialised.
        asyncAppender.start();

        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Give each mock a distinct name – otherwise AppenderAttachableImpl may treat them as the same
        // and replace the first with the second.
        Mockito.when(mockAppender1.getName()).thenReturn("mockAppender1");
        Mockito.when(mockAppender2.getName()).thenReturn("mockAppender2");

        // Act: attach the mock appenders.
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);

        // Verify that iteratorForAppenders returns an iterator over the attached appenders in order.
        Iterator<Appender<String>> iterator = asyncAppender.iteratorForAppenders();
        List<Appender<String>> iterated = new ArrayList<>();
        iterator.forEachRemaining(iterated::add);
        assertThat("Iterator should contain both attached appenders in insertion order",
                iterated, Matchers.contains(mockAppender1, mockAppender2));

        // Remove the first appender and verify that the iterator reflects the change.
        asyncAppender.detachAppender(mockAppender1);
        Iterator<Appender<String>> iteratorAfterDetach = asyncAppender.iteratorForAppenders();
        List<Appender<String>> iteratedAfterDetach = new ArrayList<>();
        iteratorAfterDetach.forEachRemaining(iteratedAfterDetach::add);
        assertThat("Iterator should reflect removal of the first appender",
                iteratedAfterDetach, Matchers.contains(mockAppender2));
    }
}

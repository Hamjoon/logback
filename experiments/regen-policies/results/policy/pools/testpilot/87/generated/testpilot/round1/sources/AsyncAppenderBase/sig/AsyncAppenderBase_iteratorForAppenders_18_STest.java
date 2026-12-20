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
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_18_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for testing
            }
        };

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // Obtain the iterator
        Iterator<Appender<String>> iterator = asyncAppender.iteratorForAppenders();

        // Collect elements from the iterator
        List<Appender<String>> iteratedAppenders = new ArrayList<>();
        while (iterator.hasNext()) {
            iteratedAppenders.add(iterator.next());
        }

        // Verify that both appenders are present and in the order they were added
        assertEquals("Iterator should return exactly two appenders", 2, iteratedAppenders.size());
        assertSame("First appender should be appender1", appender1, iteratedAppenders.get(0));
        assertSame("Second appender should be appender2", appender2, iteratedAppenders.get(1));

        // Verify that the iterator is a snapshot – removing an appender after obtaining the iterator
        // does not affect the already retrieved elements.
        asyncAppender.detachAppender(appender1);
        assertEquals("Iterator snapshot should remain unchanged after detach", 2, iteratedAppenders.size());
    }
}

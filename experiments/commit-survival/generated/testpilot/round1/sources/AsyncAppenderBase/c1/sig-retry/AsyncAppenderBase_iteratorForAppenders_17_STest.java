package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link AsyncAppenderBase#iteratorForAppenders()} method.
 */
public class AsyncAppenderBase_iteratorForAppenders_17_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of this test
            }
        };

        // Create two mock appenders with distinct names (required by Logback's addAppender logic)
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Stub getName() so that the appenders are considered different
        when(appender1.getName()).thenReturn("appender1");
        when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // Obtain the iterator and collect the elements
        Iterator<Appender<String>> iterator = asyncAppender.iteratorForAppenders();
        List<Appender<String>> iteratedAppenders = new ArrayList<>();
        while (iterator.hasNext()) {
            iteratedAppenders.add(iterator.next());
        }

        // Verify that both appenders are present and in the order they were added
        assertThat(iteratedAppenders, Matchers.contains(appender1, appender2));

        // Also verify that the iterator is not null and has the expected size
        assertNotNull("Iterator should not be null", iterator);
        assertEquals("Iterator should have iterated over two appenders", 2, iteratedAppenders.size());
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_17_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create a concrete AsyncAppenderBase instance (append is a no‑op for the test)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        // Verify that an empty iterator is returned when no appenders are attached
        Iterator<Appender<String>> emptyIter = asyncAppender.iteratorForAppenders();
        assertFalse("Iterator should have no elements when no appenders are attached", emptyIter.hasNext());

        // Create two mock appenders with distinct names (otherwise AsyncAppenderBase treats them as duplicates)
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = Mockito.mock(Appender.class);

        // Give each mock a unique name so that both are accepted
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // Obtain the iterator and collect its elements
        Iterator<Appender<String>> iter = asyncAppender.iteratorForAppenders();
        List<Appender<String>> collected = new ArrayList<>();
        while (iter.hasNext()) {
            collected.add(iter.next());
        }

        // The iterator should contain exactly the two attached appenders
        assertThat("Iterator should contain exactly the attached appenders",
                collected, Matchers.containsInAnyOrder(appender1, appender2));

        // Ensure that the iterator does not expose internal mutable state
        // (e.g., removing from the collected list should not affect the appender list)
        collected.clear();
        Iterator<Appender<String>> secondIter = asyncAppender.iteratorForAppenders();
        List<Appender<String>> secondCollected = new ArrayList<>();
        secondIter.forEachRemaining(secondCollected::add);
        assertThat("Second iterator should still see both appenders after external list modification",
                secondCollected, Matchers.containsInAnyOrder(appender1, appender2));
    }
}

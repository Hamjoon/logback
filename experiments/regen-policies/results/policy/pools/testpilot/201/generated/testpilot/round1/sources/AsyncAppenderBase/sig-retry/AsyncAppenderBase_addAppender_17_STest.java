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
import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#addAppender(Appender)}.
 */
public class AsyncAppenderBase_addAppender_17_STest {

    @Test
    public void testAddAppender() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – we are only interested in the addAppender behaviour
            }
        };

        // Mock an Appender that returns a known name
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("MOCK");

        // Add the mock appender
        asyncAppender.addAppender(mockAppender);

        // Verify that the appender is now attached and can be retrieved by name
        assertThat(asyncAppender.getAppender("MOCK"), Matchers.sameInstance(mockAppender));

        // Verify that the iterator reports at least one attached appender
        assertThat(asyncAppender.iteratorForAppenders().hasNext(), Matchers.is(true));

        // Adding a null appender should be ignored (no exception, no new entry)
        asyncAppender.addAppender(null);

        // Count the attached appenders – should still be exactly one
        int count = 0;
        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        while (it.hasNext()) {
            it.next(); // advance iterator
            count++;
        }
        assertEquals(1, count);
    }
}

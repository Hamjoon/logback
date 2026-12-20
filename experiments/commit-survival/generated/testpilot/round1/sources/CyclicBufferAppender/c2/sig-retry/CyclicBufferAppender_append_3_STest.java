package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link CyclicBufferAppender#append(Object)}.
 */
public class CyclicBufferAppender_append_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code append},
     * {@code setBufferSize} and {@code getCopyOfEvents} methods via public wrappers.
     */
    private static class TestAppender extends CyclicBufferAppender<String> {

        /** expose protected {@code append} */
        void publicAppend(String event) {
            super.append(event);
        }

        /** expose protected {@code setBufferSize} */
        @Override
        public void setBufferSize(int bufferSize) {
            super.setBufferSize(bufferSize);
        }

        /** expose protected {@code getCopyOfEvents} */
        @Override
        public List<String> getCopyOfEvents() {
            return super.getCopyOfEvents();
        }
    }

    @Test
    public void testAppend() {
        // Create the test appender and configure a small buffer size
        TestAppender appender = new TestAppender();
        appender.setBufferSize(2);   // keep only the last 2 events
        appender.start();           // initialise the internal CyclicBuffer

        // Append three events – the first one should be discarded because of the size limit
        appender.publicAppend("first");
        appender.publicAppend("second");
        appender.publicAppend("third");

        // Retrieve a copy of the buffered events
        List<String> events = appender.getCopyOfEvents();

        // Verify that only the last two events are present and in the correct order
        assertEquals("Buffer should contain exactly 2 events", 2, events.size());
        assertThat(events, Matchers.contains("second", "third"));
    }
}

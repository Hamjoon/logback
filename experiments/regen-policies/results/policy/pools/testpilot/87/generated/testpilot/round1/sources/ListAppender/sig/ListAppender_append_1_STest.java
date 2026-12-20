package ch.qos.logback.core.read;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ListAppender_append_1_STest {

    // Simple concrete subclass that exposes the protected append method
    private static class TestStringListAppender extends ListAppender<String> {
        public void publicAppend(String e) {
            super.append(e);
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create the test appender and verify it starts empty
        TestStringListAppender appender = new TestStringListAppender();
        assertTrue("List should be empty before append", appender.getList().isEmpty());

        // Act: invoke the protected append via the public wrapper
        String event = "sample-event";
        appender.publicAppend(event);

        // Assert: the event should be stored in the internal list
        assertEquals("List should contain exactly one element after append", 1, appender.getList().size());
        assertEquals("The stored element should be the one that was appended", event, appender.getList().get(0));
    }
}

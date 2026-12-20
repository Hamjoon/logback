package ch.qos.logback.core.read;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ListAppender_append_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * as a public method so that it can be invoked from the test.
     * It also exposes the internal list used by {@link ListAppender}
     * via a public accessor.
     */
    private static class TestableListAppender extends ListAppender<String> {
        public void publicAppend(String e) {
            super.append(e);
        }

        /** Expose the protected {@code list} field of {@link ListAppender}. */
        public List<String> getList() {
            return super.list;
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create the testable appender and verify its internal list is empty.
        TestableListAppender appender = new TestableListAppender();
        assertTrue("List should be empty before any append", appender.getList().isEmpty());

        // Act: append a single event.
        String event = "sample-event";
        appender.publicAppend(event);

        // Assert: the internal list now contains exactly the appended event.
        assertEquals("List should contain exactly one element after append", 1, appender.getList().size());
        assertEquals("The stored event should be the one that was appended", event, appender.getList().get(0));
    }
}

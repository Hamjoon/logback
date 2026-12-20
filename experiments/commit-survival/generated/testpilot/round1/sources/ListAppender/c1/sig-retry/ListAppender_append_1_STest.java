package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the protected {@code append(E)} method of {@link ListAppender}.
 */
public class ListAppender_append_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * via a public wrapper and also exposes the internal list.
     */
    private static class TestableListAppender extends ListAppender<String> {
        /** Expose the protected {@code append} method. */
        public void publicAppend(String e) {
            super.append(e);
        }

        /** Expose the internal list that {@link ListAppender} stores events in. */
        public List<String> getList() {
            // The list field is protected in ListAppender, so we can return it directly.
            return super.list;
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        TestableListAppender appender = new TestableListAppender();

        // Act
        appender.publicAppend("first");
        appender.publicAppend("second");

        // Assert
        List<String> events = appender.getList();
        assertNotNull("The internal list should not be null", events);
        assertEquals("Two events should have been appended", 2, events.size());
        assertEquals("First appended element should be 'first'", "first", events.get(0));
        assertEquals("Second appended element should be 'second'", "second", events.get(1));
        assertTrue("List should contain 'first'", events.contains("first"));
        assertTrue("List should contain 'second'", events.contains("second"));
    }
}

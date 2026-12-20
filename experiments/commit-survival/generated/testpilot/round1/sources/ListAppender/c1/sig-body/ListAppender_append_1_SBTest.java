package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the protected {@code append(E)} method of {@link ListAppender}.
 */
public class ListAppender_append_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * and the internal {@code list} for verification.
     */
    private static class TestListAppender extends ListAppender<String> {
        /** Expose the protected {@code append} as a public method for the test. */
        public void publicAppend(String e) {
            super.append(e);
        }

        /** Accessor for the internal list used by {@code ListAppender}. */
        public List<String> getList() {
            return this.list;
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        TestListAppender appender = new TestListAppender();
        String expected = "sample event";

        // Act
        appender.publicAppend(expected);

        // Assert
        List<String> internalList = appender.getList();
        assertEquals("List should contain exactly one element after append", 1, internalList.size());
        assertEquals("The element stored in the list should be the one appended", expected, internalList.get(0));
    }
}

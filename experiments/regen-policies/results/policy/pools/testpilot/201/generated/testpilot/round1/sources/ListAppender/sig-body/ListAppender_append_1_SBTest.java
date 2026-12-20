package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ListAppender_append_1_SBTest {

    // Subclass that exposes the protected append method
    private static class TestableListAppender<E> extends ListAppender<E> {
        void callAppend(E e) {
            super.append(e);
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        TestableListAppender<String> appender = new TestableListAppender<>();
        appender.start(); // ensure the appender is started (optional for this test)

        String event = "sample-event";

        // Act
        appender.callAppend(event);

        // Assert
        assertEquals("List should contain exactly one element after append", 1, appender.getList().size());
        assertEquals("The element in the list should be the one that was appended", event, appender.getList().get(0));
    }
}

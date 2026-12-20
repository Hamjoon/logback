package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ListAppender_append_1_SBTest {

    // Subclass that exposes the protected append method and the internal list
    private static class TestableListAppender<E> extends ListAppender<E> {
        void callAppend(E e) {
            super.append(e);
        }

        /**
         * Expose the internal list used by ListAppender.
         * The original ListAppender implementation does not provide a public accessor,
         * so we retrieve it via reflection.
         */
        List<E> getList() {
            try {
                java.lang.reflect.Field listField = ListAppender.class.getDeclaredField("list");
                listField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<E> list = (List<E>) listField.get(this);
                return list;
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to access ListAppender's internal list", e);
            }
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

package ch.qos.logback.core.read;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ListAppender_append_1_STest {

    // Simple concrete subclass that exposes the protected append method
    // and provides access to the internal list (which may be private in some Logback versions)
    private static class TestStringListAppender extends ListAppender<String> {
        public void publicAppend(String e) {
            super.append(e);
        }

        // Expose the internal list, using reflection if necessary
        public List<String> getList() {
            try {
                // Try to call a public getList() if it exists
                // (this will succeed on Logback versions that provide it)
                java.lang.reflect.Method m = ListAppender.class.getMethod("getList");
                @SuppressWarnings("unchecked")
                List<String> list = (List<String>) m.invoke(this);
                return list;
            } catch (NoSuchMethodException ignored) {
                // Fall back to accessing the private 'list' field directly
                try {
                    java.lang.reflect.Field f = ListAppender.class.getDeclaredField("list");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<String> list = (List<String>) f.get(this);
                    return list;
                } catch (Exception e) {
                    throw new RuntimeException("Unable to access internal list of ListAppender", e);
                }
            } catch (Exception e) {
                throw new RuntimeException("Unable to invoke getList() on ListAppender", e);
            }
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

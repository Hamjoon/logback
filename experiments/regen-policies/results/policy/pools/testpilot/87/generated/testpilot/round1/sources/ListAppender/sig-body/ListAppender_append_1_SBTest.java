package ch.qos.logback.core.read;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ListAppender_append_1_SBTest {

    // Subclass that exposes the protected append method and the internal list for verification
    private static class TestListAppender extends ListAppender<String> {
        public void publicAppend(String e) {
            super.append(e);
        }

        public java.util.List<String> getList() {
            return super.list;
        }
    }

    @Test
    public void testAppend() {
        TestListAppender appender = new TestListAppender();

        String first = "first";
        String second = "second";

        // invoke the protected append via the public wrapper
        appender.publicAppend(first);
        appender.publicAppend(second);

        java.util.List<String> list = appender.getList();

        // verify that both elements were added in the correct order
        assertEquals(2, list.size());
        assertEquals(first, list.get(0));
        assertEquals(second, list.get(1));
    }
}

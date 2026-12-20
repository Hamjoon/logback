package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ListAppender#append(Object)}.
 */
public class ListAppender_append_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * and the internal list for verification.
     */
    private static class TestListAppender extends ListAppender<String> {
        // expose protected append as a public method
        public void add(String e) {
            super.append(e);
        }

        // expose the protected list for assertions
        public java.util.List<String> getList() {
            return super.list;
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        TestListAppender appender = new TestListAppender();

        // Act
        appender.add("first");
        appender.add("second");

        // Assert
        java.util.List<String> captured = appender.getList();
        assertThat("ListAppender should contain exactly two elements", captured, Matchers.hasSize(2));
        assertThat("Elements should be added in order", captured, Matchers.contains("first", "second"));
    }
}

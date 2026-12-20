package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link StringListAppender}.
 */
public class StringListAppender_append_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method and the
     * internal list for verification.
     */
    private static class TestableStringListAppender extends StringListAppender<String> {
        /** Expose the protected {@code append} method for testing. */
        public void publicAppend(String e) {
            super.append(e);
        }

        /** Expose the internal list for assertions. */
        public java.util.List<String> getListPublic() {
            return super.getList();
        }
    }

    /**
     * Verifies that {@code append(E)} adds the formatted string produced by the
     * {@link Layout} to the internal list.
     */
    @Test
    public void testAppend() {
        // Arrange: mock a Layout that returns a predictable string.
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event")).thenReturn("formatted-event");

        // Create the testable appender and wire the mock layout.
        TestableStringListAppender appender = new TestableStringListAppender();
        appender.setLayout(mockLayout);
        appender.start();

        // Act: invoke the protected method via the public wrapper.
        appender.publicAppend("event");

        // Assert: the internal list should contain the formatted string.
        assertThat(appender.getListPublic(), contains("formatted-event"));
    }
}

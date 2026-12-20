package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link StringListAppender}.
 */
public class StringListAppender_append_3_STest {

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

        // Create a concrete subclass exposing the protected append method.
        StringListAppender<String> appender = new StringListAppender<String>() {
            /** Expose the protected {@code append} method for testing. */
            public void publicAppend(String e) {
                super.append(e);
            }
        };

        // Wire the mock layout and start the appender (required by AppenderBase).
        appender.setLayout(mockLayout);
        appender.start();

        // Act: invoke the protected method via the public wrapper.
        appender.publicAppend("event");

        // Assert: the internal list should contain the formatted string.
        assertThat(appender.getList(), contains("formatted-event"));
    }
}

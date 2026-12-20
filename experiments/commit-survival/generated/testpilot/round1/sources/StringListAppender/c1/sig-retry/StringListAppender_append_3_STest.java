package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringListAppender_append_3_STest {

    /**
     * A thin wrapper that makes the protected {@code append(E)} method visible for testing
     * and also exposes the internal list that stores the formatted strings.
     */
    private static class TestableStringListAppender<E> extends StringListAppender<E> {

        /** expose the protected {@code append(E)} method */
        void publicAppend(E event) {
            super.append(event);
        }

        /**
         * Expose the internal list that holds the formatted strings.
         * The actual field name in {@link StringListAppender} is {@code list},
         * but it is private, so we retrieve it via reflection.
         *
         * @return the internal list used by the appender
         */
        @SuppressWarnings("unchecked")
        public List<E> getList() {
            try {
                java.lang.reflect.Field listField = StringListAppender.class.getDeclaredField("list");
                listField.setAccessible(true);
                return (List<E>) listField.get(this);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to access internal list of StringListAppender", e);
            }
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create a mock Layout that returns a predictable string for any event.
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenAnswer(invocation -> {
            String event = invocation.getArgument(0);
            return "formatted:" + event;
        });

        // Create the testable appender and inject the mock layout.
        TestableStringListAppender<String> appender = new TestableStringListAppender<>();
        appender.setLayout(mockLayout);
        // The appender must be started before it can accept events (mirroring real usage).
        appender.start();

        // Act: append a sample event.
        String sampleEvent = "sample-message";
        appender.publicAppend(sampleEvent);

        // Assert: the internal list should contain the formatted string produced by the layout.
        List<String> captured = appender.getList();
        assertNotNull("The internal list must not be null", captured);
        assertThat("Exactly one entry should have been added", captured, hasSize(1));
        assertEquals("formatted:sample-message", captured.get(0));

        // Clean up.
        appender.stop();
    }
}

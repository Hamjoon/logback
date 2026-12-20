package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getTo() {
            return "dummy-to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null or a simple PatternLayout if desired
            return null;
        }

        // Expose the protected contentType field for verification
        public String getContentType() {
            return this.contentType;
        }
    }

    @Test
    public void testSetLayout() {
        // Arrange: create appender and a mock layout
        DummySMTPAppender appender = new DummySMTPAppender();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.getContentType()).thenReturn("text/html");

        // Act: set the layout on the appender
        appender.setLayout(mockLayout);

        // Assert: the layout is stored and the content type is propagated
        assertSame("The layout should be stored unchanged", mockLayout, appender.getLayout());
        assertEquals("The content type should be taken from the layout",
                "text/html", appender.getContentType());

        // Verify that getContentType() was indeed called on the layout
        Mockito.verify(mockLayout).getContentType();
    }
}

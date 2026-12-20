package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_STest {

    /**
     * Verifies that {@code setLayout} stores the supplied layout and updates the
     * appender's content type to the layout's content type.
     */
    @Test
    public void testSetLayout() {
        // Arrange – create a concrete SMTPAppenderBase instance with minimal stubs
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override protected void append(Object eventObject) { /* no‑op */ }
            @Override public String getSubject() { return null; }
            @Override public String getFrom() { return null; }
            @Override public String getTo() { return null; }
            @Override public String getSMTPHost() { return null; }
            @Override public int getSMTPPort() { return 0; }
            @Override public String getUsername() { return null; }
            @Override public String getPassword() { return null; }
            @Override public EventEvaluator<Object> getEvaluator() { return null; }
        };

        // Mock a Layout that returns a specific content type
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.getContentType()).thenReturn("text/html");

        // Act – set the layout
        appender.setLayout(mockLayout);

        // Assert – the layout is stored
        assertSame("The layout should be stored unchanged", mockLayout, appender.getLayout());

        // Assert – the content type is updated to the layout's content type
        assertEquals("Content type should be taken from the layout",
                "text/html", appender.getContentType());
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_STest {

    /**
     * Verifies that {@code setLayout} stores the supplied layout and updates the
     * appender's content type to the layout's content type.
     */
    @Test
    public void testSetLayout() throws Exception {
        // Create a minimal concrete instance of the abstract class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public String getSubject() {
                return null;
            }

            @Override
            public String getFrom() {
                return null;
            }

            @Override
            public String getTo() {
                return null;
            }

            @Override
            public String getSMTPHost() {
                return null;
            }

            @Override
            public int getSMTPPort() {
                return 0;
            }

            @Override
            public String getUsername() {
                return null;
            }

            @Override
            public String getPassword() {
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple stub – we do not need a fully functional PatternLayout for this test
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }
        };

        // Mock a Layout that returns a specific content type
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.getContentType()).thenReturn("text/html");

        // Act – set the layout
        appender.setLayout(mockLayout);

        // --------------------------------------------------------------------
        // Verify that the layout field now holds the mock instance
        // --------------------------------------------------------------------
        Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        Object storedLayout = layoutField.get(appender);
        assertSame("The layout should be stored unchanged", mockLayout, storedLayout);

        // --------------------------------------------------------------------
        // Verify that the content type field has been updated from the layout
        // --------------------------------------------------------------------
        Field contentTypeField = SMTPAppenderBase.class.getDeclaredField("contentType");
        contentTypeField.setAccessible(true);
        String storedContentType = (String) contentTypeField.get(appender);
        assertEquals("Content type should be taken from the layout",
                "text/html", storedContentType);
    }
}

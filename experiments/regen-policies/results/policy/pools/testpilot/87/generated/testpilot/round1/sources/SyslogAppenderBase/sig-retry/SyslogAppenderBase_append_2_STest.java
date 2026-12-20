package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_append_2_STest {

    /**
     * Tests that {@link SyslogAppenderBase#append(Object)} forwards the formatted
     * message to {@code sendMessage(String)} when the layout returns a non‑null
     * string, and that it does nothing when the layout returns {@code null}.
     */
    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // Arrange – a concrete SyslogAppenderBase that records the message sent.
        // --------------------------------------------------------------------
        class TestAppender extends SyslogAppenderBase<Object> {
            String sentMessage = null;

            @Override
            protected void sendMessage(String message) {
                // capture the message instead of really sending it
                this.sentMessage = message;
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // For the purpose of this test the severity is irrelevant;
                // we simply return INFO.
                return Severity.INFO;
            }
        }

        // Mock a Layout that we can control the output of.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // --------------------------------------------------------------------
        // First scenario – layout returns a non‑null string.
        // --------------------------------------------------------------------
        Mockito.when(mockLayout.doLayout(Mockito.any()))
               .thenReturn("formatted‑message");

        TestAppender appender = new TestAppender();
        appender.setLayout(mockLayout);
        appender.start();               // marks the appender as started

        // Act
        appender.append(new Object());

        // Assert
        assertEquals("formatted‑message", appender.sentMessage);
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(Mockito.any());

        // --------------------------------------------------------------------
        // Second scenario – layout returns null (nothing should be sent).
        // --------------------------------------------------------------------
        // Reset interactions and the captured message.
        Mockito.reset(mockLayout);
        appender.sentMessage = null;

        Mockito.when(mockLayout.doLayout(Mockito.any()))
               .thenReturn(null);

        // Act
        appender.append(new Object());

        // Assert
        assertNull("No message should be sent when layout returns null", appender.sentMessage);
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(Mockito.any());
    }
}

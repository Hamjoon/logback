package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setLayout_47_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#setLayout(Layout)} correctly stores the supplied layout.
     * The test creates a concrete subclass of the abstract {@code SMTPAppenderBase},
     * injects a mock {@code Layout} via {@code setLayout}, and then uses reflection
     * to read the protected {@code layout} field to ensure it was set.
     */
    @Test
    public void testSetLayout() throws Exception {
        // Arrange: a mock layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Create a minimal concrete implementation of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }
        };

        // Act: set the layout
        appender.setLayout(mockLayout);

        // Assert: the protected field 'layout' now references the mock layout
        Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        Object fieldValue = layoutField.get(appender);

        assertNotNull("Layout field should not be null after setLayout", fieldValue);
        assertSame("Layout field should reference the layout passed to setLayout", mockLayout, fieldValue);
    }
}

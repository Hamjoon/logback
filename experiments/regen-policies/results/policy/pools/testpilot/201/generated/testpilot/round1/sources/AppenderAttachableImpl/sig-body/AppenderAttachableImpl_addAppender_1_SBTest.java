package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_addAppender_1_SBTest {

    @Test
    public void testAddAppender() {
        // Arrange
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Act: add a non‑null appender
        attachable.addAppender(mockAppender);

        // Assert: the appender list contains the added appender exactly once
        assertEquals("Appender list size should be 1 after first addition", 1, attachable.getAppenderList().size());
        assertSame("The stored appender should be the same instance that was added", mockAppender,
                attachable.getAppenderList().get(0));

        // Act: add the same appender again (should not duplicate)
        attachable.addAppender(mockAppender);

        // Assert: size remains unchanged
        assertEquals("Appender list size should remain 1 when adding duplicate", 1, attachable.getAppenderList().size());

        // Act & Assert: adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}

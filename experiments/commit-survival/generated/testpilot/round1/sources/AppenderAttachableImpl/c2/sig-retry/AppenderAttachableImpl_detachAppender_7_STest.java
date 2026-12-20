package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_STest {

    @Test
    public void testDetachAppender() {
        // Create an attachable instance for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock an appender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially detaching a non‑added appender should return false
        assertFalse("Detaching a non‑added appender must return false",
                attachable.detachAppender(mockAppender));

        // Add the mock appender
        attachable.addAppender(mockAppender);

        // Detach the previously added appender – should succeed and return true
        assertTrue("Detaching an existing appender must return true",
                attachable.detachAppender(mockAppender));

        // The same appender is no longer attached; subsequent detach should return false
        assertFalse("Detaching the same appender again must return false",
                attachable.detachAppender(mockAppender));

        // Detaching a null reference must also return false (guard clause)
        // Cast null to the Appender type to avoid ambiguity with the overload that takes a String name.
        assertFalse("Detaching a null appender must return false",
                attachable.detachAppender((Appender<String>) null));
    }
}

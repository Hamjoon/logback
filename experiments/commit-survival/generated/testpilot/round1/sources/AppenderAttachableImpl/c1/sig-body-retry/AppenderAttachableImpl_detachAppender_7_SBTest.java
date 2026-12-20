package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SBTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and a mock appender
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Act & Assert: detaching a null appender must return false.
        // The cast resolves the overload ambiguity between detachAppender(Appender<E>) and detachAppender(String).
        assertFalse("Detaching null should return false",
                attachable.detachAppender((Appender<String>) null));

        // Add the mock appender so that it can be detached later
        attachable.addAppender(mockAppender);

        // Detach the previously added appender – should succeed
        assertTrue("Detaching an attached appender should return true",
                attachable.detachAppender(mockAppender));

        // The same appender is no longer attached; a second detach should return false
        assertFalse("Detaching an appender that is no longer attached should return false",
                attachable.detachAppender(mockAppender));
    }
}

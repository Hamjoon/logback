package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_21_SBTest {

    @Test
    public void testDetachAppender() {
        // Create an AsyncAppenderBase for String events
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {};

        // Create a mock Appender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially the appender is not attached
        assertFalse(asyncAppender.isAttached(mockAppender));

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender));

        // Detach the appender – should return true and the appender is no longer attached
        boolean firstDetachResult = asyncAppender.detachAppender(mockAppender);
        assertTrue("detachAppender should return true when the appender was attached", firstDetachResult);
        assertFalse("Appender should no longer be attached after successful detach", asyncAppender.isAttached(mockAppender));

        // Detach again – should return false because it is already detached
        boolean secondDetachResult = asyncAppender.detachAppender(mockAppender);
        assertFalse("detachAppender should return false when the appender was not attached", secondDetachResult);
    }
}

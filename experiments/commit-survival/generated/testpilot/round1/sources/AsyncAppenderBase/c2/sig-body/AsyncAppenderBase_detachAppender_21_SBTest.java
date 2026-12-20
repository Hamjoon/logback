package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_21_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it in the test. The {@code append} method is a no‑op because the
     * behaviour under test (detaching) does not depend on actual logging.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op
        }
    }

    @Test
    public void testDetachAppender() {
        // Arrange: create the async appender and a mock appender to attach/detach.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        asyncAppender.start(); // start to make it fully initialised (not strictly required)

        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);

        // Attach the mock appender.
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Act 1: detach the attached appender.
        boolean firstDetachResult = asyncAppender.detachAppender(mockAppender);

        // Assert 1: detach should succeed and the appender should no longer be attached.
        assertTrue("detachAppender should return true for an attached appender", firstDetachResult);
        assertFalse("Appender should no longer be attached after successful detach", asyncAppender.isAttached(mockAppender));

        // Act 2: attempt to detach the same appender again.
        boolean secondDetachResult = asyncAppender.detachAppender(mockAppender);

        // Assert 2: second detach should return false because the appender is no longer attached.
        assertFalse("detachAppender should return false when the appender is not attached", secondDetachResult);
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.Appender;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_23_SBTest {

    @Test
    public void testDetachAppender() {
        // Create an AsyncAppenderBase instance (generic type Object is sufficient for the test)
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>();

        // Mock an Appender and give it a name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender to the async appender
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach using the correct name – should return true and actually remove the appender
        boolean firstDetachResult = asyncAppender.detachAppender("myAppender");
        assertTrue("detachAppender should return true for an existing appender", firstDetachResult);
        assertFalse("Appender should no longer be attached after successful detach", asyncAppender.isAttached(mockAppender));

        // Trying to detach the same appender again – should return false
        boolean secondDetachResult = asyncAppender.detachAppender("myAppender");
        assertFalse("detachAppender should return false when the appender is no longer present", secondDetachResult);

        // Detach a name that was never attached – should also return false
        boolean unknownDetachResult = asyncAppender.detachAppender("unknown");
        assertFalse("detachAppender should return false for a name that was never attached", unknownDetachResult);
    }
}

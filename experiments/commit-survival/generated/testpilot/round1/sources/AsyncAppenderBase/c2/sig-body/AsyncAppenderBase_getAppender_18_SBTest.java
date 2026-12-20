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

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_18_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * satisfies the abstract contract but does not perform any real logging.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        protected AsyncAppenderBase.EventDelayable<Object> buildEventDelayable(Object eventObject) {
            // Return null – the delayable is irrelevant for the getAppender test.
            return null;
        }
    }

    @Test
    public void testGetAppender() {
        // Create the AsyncAppenderBase instance.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // Create a mock Appender and give it a name.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender.
        asyncAppender.addAppender(mockAppender);

        // The name we attached should be retrievable.
        assertSame("Appender retrieved by name should be the same instance that was added",
                mockAppender, asyncAppender.getAppender("myAppender"));

        // A name that was never added should yield null.
        assertNull("Requesting an unknown appender name should return null",
                asyncAppender.getAppender("unknown"));
    }
}

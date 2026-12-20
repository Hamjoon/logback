package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)}.
 */
public class SMTPAppenderBase_setCyclicBufferTracker_24_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it for testing. The abstract methods are stubbed with simple
     * constant values.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getBody() {
            return "test-body";
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Minimal implementation sufficient for the test – we do not need a fully
            // functional PatternLayout, just a non‑null instance.
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            return pl;
        }
    }

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Arrange: create the appender and a mock CyclicBufferTracker
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);

        // Act: set the tracker via the method under test
        appender.setCyclicBufferTracker(mockTracker);

        // Assert: the private field 'cbTracker' now holds the mock instance
        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        Object fieldValue = cbTrackerField.get(appender);

        assertThat("cbTracker field should reference the tracker passed to setCyclicBufferTracker",
                fieldValue, sameInstance(mockTracker));
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.io.File;

/**
 * Tests the behaviour of {@link RollingFileAppender#subAppend(Object)}.
 * The test verifies that:
 * <ul>
 *   <li>the triggering policy is consulted</li>
 *   <li>a rollover is performed when the policy signals a trigger</li>
 *   <li>the event is still passed to the superclass (i.e. {@code append}) after the rollover check</li>
 * </ul>
 */
public class RollingFileAppender_subAppend_6_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code subAppend} method
     * and overrides {@code rollover} and {@code append} so that no real I/O occurs.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        boolean rolloverCalled = false;
        boolean appendCalled = false;

        /** expose subAppend for the test */
        void doSubAppend(Object event) {
            super.subAppend(event);
        }

        @Override
        public void rollover() {               // changed to public to match the superclass
            rolloverCalled = true;
        }

        @Override
        protected void append(Object event) {
            // No real I/O – just record that the method was invoked.
            appendCalled = true;
        }
    }

    @Test
    public void testSubAppend() {
        // Arrange ------------------------------------------------------------
        TestRollingFileAppender appender = new TestRollingFileAppender();

        // Mock a TriggeringPolicy that always signals a rollover.
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockPolicy.isTriggeringEvent(ArgumentMatchers.any(File.class), ArgumentMatchers.any()))
               .thenReturn(true);

        // Inject the mock policy into the appender.
        appender.setTriggeringPolicy(mockPolicy);

        // A dummy event – the concrete type is irrelevant for this test.
        Object dummyEvent = new Object();

        // Act ----------------------------------------------------------------
        appender.doSubAppend(dummyEvent);

        // Assert -------------------------------------------------------------
        // 1. The triggering policy must have been consulted.
        Mockito.verify(mockPolicy).isTriggeringEvent(
                ArgumentMatchers.any(File.class),
                ArgumentMatchers.eq(dummyEvent));

        // 2. Because the policy returned true, rollover() must have been invoked.
        assertTrue("Rollover should have been performed", appender.rolloverCalled);

        // 3. After the rollover check, the event must be passed to the superclass
        //    which ultimately calls our overridden append().
        assertTrue("Append should have been called after rollover check", appender.appendCalled);
    }
}

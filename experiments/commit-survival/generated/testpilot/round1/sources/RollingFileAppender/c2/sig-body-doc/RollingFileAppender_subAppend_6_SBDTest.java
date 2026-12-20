package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;

/**
 * Tests the protected {@code subAppend(E)} method of {@link RollingFileAppender}.
 * The test verifies that when the {@link TriggeringPolicy} signals a rollover,
 * the {@code rollover()} method is invoked before delegating to the superclass
 * implementation.
 */
public class RollingFileAppender_subAppend_6_SBDTest {

    /**
     * A concrete subclass that exposes the {@code rolled} flag so we can
     * assert that {@code rollover()} was executed.
     */
    private static class TestAppender extends RollingFileAppender<Object> {
        boolean rolled = false;

        @Override
        protected void rollover() {
            rolled = true; // record that rollover was called
        }
    }

    @Test
    public void testSubAppend() {
        // --- arrange ---------------------------------------------------------
        // create the test appender
        TestAppender appender = new TestAppender();

        // mock the triggering policy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);
        // make the policy report that a rollover is required
        Mockito.when(mockPolicy.isTriggeringEvent(Mockito.anyString(), Mockito.any()))
               .thenReturn(true);

        // inject the mock policy
        appender.setTriggeringPolicy(mockPolicy);

        // set a dummy active file name (protected field, accessible because we are in the same package)
        appender.currentlyActiveFile = "dummy.log";

        // avoid real file I/O – use an in‑memory output stream
        appender.setOutputStream(new ByteArrayOutputStream());

        // a dummy event (type is Object because RollingFileAppender is generic)
        Object event = new Object();

        // --- act -------------------------------------------------------------
        appender.subAppend(event);

        // --- assert ----------------------------------------------------------
        // verify that the policy was consulted with the correct arguments
        Mockito.verify(mockPolicy).isTriggeringEvent("dummy.log", event);

        // verify that rollover() was indeed called
        assertTrue("Rollover should have been triggered", appender.rolled);
    }
}

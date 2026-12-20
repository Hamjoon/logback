package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.*;

/**
 * Tests the {@code start()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_STest {

    /**
     * A minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that exposes the protected fields needed for verification.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // -----------------------------------------------------------------
        // Abstract methods – they are not used by {@code start()}, so we can
        // provide trivial implementations.
        // -----------------------------------------------------------------
        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        // -----------------------------------------------------------------
        // TriggeringPolicy method – not needed for this test, but must be
        // implemented because it is abstract in the super‑type.
        // -----------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // The policy under test does not use this method, so a constant
            // return value is sufficient.
            return false;
        }

        // -----------------------------------------------------------------
        // Helper getters for the test – they simply expose the protected fields.
        // -----------------------------------------------------------------
        @Override
        public ArchiveRemover getArchiveRemover() {
            return this.archiveRemover;
        }

        public RollingCalendar getRollingCalendar() {
            return this.rc;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Prepare a mock Context – the policy only uses it for logging.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // -----------------------------------------------------------------
        // 2. Create the concrete policy and configure the mandatory properties.
        // -----------------------------------------------------------------
        ConcretePolicy policy = new ConcretePolicy();
        policy.setContext(mockContext);
        // a valid file name pattern containing a date token
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        // optional but useful for the ArchiveRemover
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        policy.start();

        // -----------------------------------------------------------------
        // 4. Verify the expected state after start().
        // -----------------------------------------------------------------
        // The policy itself must report that it has started.
        assertTrue("Policy should be started", policy.isStarted());

        // The ArchiveRemover created by start() must also be started.
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover should have been created", remover);
        assertTrue("ArchiveRemover should be started", remover.isStarted());

        // The RollingCalendar must have been initialised with the date pattern
        // extracted from the file name pattern (i.e. "yyyy-MM-dd").
        RollingCalendar rc = policy.getRollingCalendar();
        assertNotNull("RollingCalendar should have been created", rc);
        assertEquals("RollingCalendar pattern must match the date token",
                "yyyy-MM-dd", rc.getDatePattern());

        // No errors should have been added to the context (verify that the
        // context's addError method was never called).
        Mockito.verify(mockContext, Mockito.never()).addError(Mockito.anyString());
    }
}

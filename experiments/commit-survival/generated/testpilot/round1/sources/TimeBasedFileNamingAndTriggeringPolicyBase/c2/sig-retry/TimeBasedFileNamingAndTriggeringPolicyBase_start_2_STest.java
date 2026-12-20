package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_STest {

    /**
     * Minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * exposing the protected state needed for verification.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // ----------------------------------------------------------------------
        // Abstract method stubs – they are not exercised by this test.
        // ----------------------------------------------------------------------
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
        public void rollover() {
            // no‑op
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }

        // The TriggeringPolicy interface also defines a two‑argument variant.
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        // ----------------------------------------------------------------------
        // Helper accessors for the test.
        // ----------------------------------------------------------------------
        boolean isStartedPublic() {
            return super.isStarted();
        }

        RollingCalendar getRollingCalendar() {
            return this.rc; // protected field in the base class
        }

        public ArchiveRemover getArchiveRemover() {
            return this.archiveRemover; // protected field in the base class
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------
        // Arrange – create a policy instance with a valid file name pattern
        // --------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // Mock a Logback Context – the policy only needs a non‑null context.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // A pattern that contains a valid date token – required for start().
        // Using '/' directly instead of CoreConstants.FS to avoid version‑specific issues.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}/logfile.log");

        // --------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------
        policy.start();

        // --------------------------------------------------------------
        // Assert – the policy should be started and its internal helpers
        //          correctly initialised.
        // --------------------------------------------------------------
        assertTrue("Policy should be marked as started", policy.isStartedPublic());

        // RollingCalendar must be created because the pattern contains a date token.
        assertNotNull("RollingCalendar should be initialised", policy.getRollingCalendar());

        // ArchiveRemover must be created.
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover should be initialised", remover);
        // In some Logback versions ArchiveRemover does not expose isStarted(),
        // so we only verify that it is non‑null here.
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_STest {

    /**
     * Verifies that {@code TimeBasedFileNamingAndTriggeringPolicyBase#isStarted()}
     * returns {@code false} before the policy is started and {@code true}
     * after a successful start when all mandatory components are supplied.
     */
    @Test
    public void testIsStarted() {
        // -----------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract base class.
        // -----------------------------------------------------------------
        class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

            // The abstract methods that the base class requires.
            // No @Override annotation is used to stay compatible with
            // different Logback versions where the signatures may differ.
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                return "dummy";
            }

            public String getCurrentPeriodsFileName() {
                return "dummy";
            }

            public String getElapsedPeriodsFileName() {
                return "dummy";
            }

            public boolean isTriggeringEvent(File activeFile, Object event) {
                return false;
            }
        }

        DummyPolicy policy = new DummyPolicy();

        // Before start the policy must report not started.
        assertFalse("Policy should not be started before start() is called",
                policy.isStarted());

        // -----------------------------------------------------------------
        // 2. Prepare the required collaborators (mocked with Mockito).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        DateTokenConverter mockDtc = Mockito.mock(DateTokenConverter.class);
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // -----------------------------------------------------------------
        // 3. Wire the policy with the mandatory configuration.
        // -----------------------------------------------------------------
        policy.setContext(mockContext);
        // Use a literal suffix – the constant FINAL_FILE_SUFFIX does not exist
        // in the version of CoreConstants used for the test.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");

        // The setters for the collaborators are protected in the base class.
        // Because this test resides in the same package we can assign the
        // fields directly.
        policy.dtc = mockDtc;
        policy.rc = mockRc;
        policy.archiveRemover = mockRemover;

        // -----------------------------------------------------------------
        // 4. Start the policy and verify that it reports started.
        // -----------------------------------------------------------------
        policy.start();
        assertTrue("Policy should be started after successful start()", policy.isStarted());

        // -----------------------------------------------------------------
        // 5. Clean‑up (optional, but good practice).
        // -----------------------------------------------------------------
        policy.stop();
    }
}

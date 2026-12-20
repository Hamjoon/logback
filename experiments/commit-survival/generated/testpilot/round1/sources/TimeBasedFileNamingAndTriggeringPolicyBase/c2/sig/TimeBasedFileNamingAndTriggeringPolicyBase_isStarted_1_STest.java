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
            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                return "dummy";
            }

            @Override
            public String getCurrentPeriodsFileName() {
                return "dummy";
            }

            @Override
            public String getElapsedPeriodsFileName() {
                return "dummy";
            }

            @Override
            public boolean isTriggeringEvent(File activeFile, Object event) {
                return false;
            }
        }

        DummyPolicy policy = new DummyPolicy();

        // Before start the policy must report not started.
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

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
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}" + CoreConstants.FINAL_FILE_SUFFIX);
        policy.setDateTokenConverter(mockDtc);
        policy.setRollingCalendar(mockRc);
        policy.setArchiveRemover(mockRemover);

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

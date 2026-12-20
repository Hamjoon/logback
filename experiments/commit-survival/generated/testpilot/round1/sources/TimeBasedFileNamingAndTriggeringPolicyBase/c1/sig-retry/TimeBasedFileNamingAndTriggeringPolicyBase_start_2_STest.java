package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_STest {

    /**
     * Concrete implementation of the abstract {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that simply returns {@code false} for the triggering decision and {@code null} for the
     * file‑name related methods.  This is sufficient for exercising the {@code start()} logic.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // No triggering logic needed for this test
            return false;
        }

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
    }

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a concrete policy, give it a valid pattern
        // ------------------------------------------------------------
        ConcretePolicy policy = new ConcretePolicy();

        // give the policy a real context (required for internal components)
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // a simple, valid pattern containing a date token
        FileNamePattern fnp = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", context);
        policy.setFileNamePattern(fnp);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        policy.start();

        // ------------------------------------------------------------
        // Assert – the policy should be marked as started and all
        // internal collaborators must have been initialised.
        // ------------------------------------------------------------
        assertTrue("Policy should be started", policy.isStarted());

        // Use reflection to fetch the protected fields that are set in start()
        Field fileNamePatternField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        Object fileNamePatternObj = fileNamePatternField.get(policy);
        assertNotNull("fileNamePattern must be initialised", fileNamePatternObj);
        assertTrue(fileNamePatternObj instanceof FileNamePattern);

        Field dtcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dtc");
        dtcField.setAccessible(true);
        Object dtcObj = dtcField.get(policy);
        assertNotNull("DateTokenConverter (dtc) must be initialised", dtcObj);
        assertTrue(dtcObj instanceof DateTokenConverter);

        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        Object rcObj = rcField.get(policy);
        assertNotNull("RollingCalendar (rc) must be initialised", rcObj);
        assertTrue(rcObj instanceof RollingCalendar);

        Field archiveRemoverField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        Object archiveRemoverObj = archiveRemoverField.get(policy);
        assertNotNull("ArchiveRemover must be initialised", archiveRemoverObj);
        assertTrue(archiveRemoverObj instanceof ArchiveRemover);
    }
}

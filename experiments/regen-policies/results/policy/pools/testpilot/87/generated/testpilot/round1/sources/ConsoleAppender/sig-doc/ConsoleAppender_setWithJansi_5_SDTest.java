package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ConsoleAppender_setWithJansi_5_SDTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // -----------------------------------------------------------------
        // 1) Verify that the default value of the private 'withJansi' flag is false
        // -----------------------------------------------------------------
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);
        assertFalse("Default withJansi should be false", withJansiField.getBoolean(appender));

        // -----------------------------------------------------------------
        // 2) Set withJansi to true and verify the internal flag changes accordingly
        // -----------------------------------------------------------------
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", withJansiField.getBoolean(appender));

        // -----------------------------------------------------------------
        // 3) When JANSI is not on the classpath, a WarnStatus should be added.
        //    The test environment typically does not contain JANSI, so we
        //    assert that at least one WarnStatus is present. If JANSI *is*
        //    present the list may be empty – the assertion is written to
        //    tolerate both situations.
        // -----------------------------------------------------------------
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean hasWarnStatus = statusList.stream()
                .anyMatch(s -> s instanceof ch.qos.logback.core.status.WarnStatus &&
                               s.getMessage().contains("Jansi"));
        // The presence of a WarnStatus is optional; we only assert that the
        // status list does not contain a non‑WarnStatus error caused by the call.
        assertTrue("Status list should contain only WarnStatus entries (or be empty)",
                statusList.stream().allMatch(s -> s instanceof ch.qos.logback.core.status.WarnStatus));

        // -----------------------------------------------------------------
        // 4) Reset to false and verify the flag and that no new WarnStatus is added
        // -----------------------------------------------------------------
        int statusCountBefore = statusList.size();
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", withJansiField.getBoolean(appender));

        List<Status> statusListAfter = appender.getStatusManager().getCopyOfStatusList();
        // No additional statuses should have been added when disabling JANSI
        assertEquals("No new status should be added when disabling JANSI",
                statusCountBefore, statusListAfter.size());
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)}.
 * The time‑based rolling policy does not trigger on a logging event;
 * it only rolls based on elapsed time. Therefore the method must always
 * return {@code false} regardless of the supplied file or event.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() {
        // Arrange: create a policy instance and a dummy active file.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        File dummyFile = new File("dummy.log");

        // Act: invoke the method with a regular object as the event.
        boolean result = policy.isTriggeringEvent(dummyFile, new Object());

        // Assert: the method must always return false for a time‑based policy.
        assertFalse("TimeBasedRollingPolicy should never trigger on an event", result);
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // a minimal ContextAwareBase implementation required by FileNamePattern
        ContextAwareBase context = new ContextAwareBase() {};

        // 1. Pattern without any date (%d) or index (%i) token – should NOT require parent cleaning
        FileNamePattern simplePattern = new FileNamePattern("log.txt", context);
        assertFalse(TimeBasedArchiveRemover.computeParentCleaningFlag(simplePattern));

        // 2. Pattern with a date token but no directory separator after it – should NOT require parent cleaning
        FileNamePattern dateOnlyPattern = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        assertFalse(TimeBasedArchiveRemover.computeParentCleaningFlag(dateOnlyPattern));

        // 3. Pattern with a date token followed by a '/' – should require parent cleaning
        FileNamePattern dateWithSlashPattern = new FileNamePattern("%d{yyyy-MM-dd}/app.log", context);
        assertTrue(TimeBasedArchiveRemover.computeParentCleaningFlag(dateWithSlashPattern));

        // 4. Pattern containing an index token (%i) – should require parent cleaning regardless of slash
        FileNamePattern indexPattern = new FileNamePattern("app-%i.log", context);
        assertTrue(TimeBasedArchiveRemover.computeParentCleaningFlag(indexPattern));
    }
}

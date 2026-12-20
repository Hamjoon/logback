package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange
        ContextBase context = new ContextBase();

        // 1. Slash inside the date pattern → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}.log", context);
        RollingCalendar rc1 = new RollingCalendar(patternWithSlashInDate, context);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover(patternWithSlashInDate, rc1);
        assertTrue("Slash inside date pattern must trigger parent cleaning",
                remover1.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Slash in a literal after the date token → should also require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i.txt", context);
        RollingCalendar rc2 = new RollingCalendar(patternWithSlashInLiteral, context);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover(patternWithSlashInLiteral, rc2);
        assertTrue("Slash in literal after date token must trigger parent cleaning",
                remover2.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. No slash anywhere → parent cleaning not required
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        RollingCalendar rc3 = new RollingCalendar(patternWithoutSlash, context);
        TimeBasedArchiveRemover remover3 = new TimeBasedArchiveRemover(patternWithoutSlash, rc3);
        assertFalse("Pattern without any slash must not trigger parent cleaning",
                remover3.computeParentCleaningFlag(patternWithoutSlash));
    }
}

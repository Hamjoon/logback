package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        ContextBase context = new ContextBase();

        // 1. Slash inside the date pattern → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}.log", context);
        assertTrue("Slash inside date pattern must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Slash in a literal after the date token → should also require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i.txt", context);
        assertTrue("Slash in literal after date token must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. No slash anywhere → parent cleaning not required
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        assertFalse("Pattern without any slash must not trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange
        ContextBase context = new ContextBase();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // 1) Date pattern itself contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}.log", context);
        assertTrue("Slash inside date pattern must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2) Literal after the date token contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/app.log", context);
        assertTrue("Slash in literal after date token must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3) No '/' anywhere in the pattern → should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        assertFalse("Pattern without any slash must not trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}

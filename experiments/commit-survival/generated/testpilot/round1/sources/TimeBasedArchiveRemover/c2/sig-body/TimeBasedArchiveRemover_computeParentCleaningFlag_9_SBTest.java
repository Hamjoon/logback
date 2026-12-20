package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: create a remover instance and a context for FileNamePattern parsing
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        ContextBase context = new ContextBase();

        // 1. Date pattern itself contains a '/' → parent cleaning required
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}", context);
        assertTrue("Should require parent cleaning when date pattern contains '/'",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Date pattern does NOT contain '/', but a literal after the date does → parent cleaning required
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i.txt", context);
        assertTrue("Should require parent cleaning when a literal after the date contains '/'",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. Neither date pattern nor any following literal contains '/' → no parent cleaning needed
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}log-%i.txt", context);
        assertFalse("Should NOT require parent cleaning when no '/' appears in pattern",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: a context required by FileNamePattern
        ContextBase context = new ContextBase();

        // Pattern that contains a sub‑folder (the %d conversion is inside a directory)
        FileNamePattern patternWithSubfolder = new FileNamePattern("logs/%d{yyyy-MM-dd}/app.log", context);
        // Pattern that does NOT create sub‑folders (date conversion is part of the file name)
        FileNamePattern patternWithoutSubfolder = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", context);

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Act
        boolean flagWithSubfolder = remover.computeParentCleaningFlag(patternWithSubfolder);
        boolean flagWithoutSubfolder = remover.computeParentCleaningFlag(patternWithoutSubfolder);

        // Assert
        assertTrue("Pattern with sub‑folder should set parent cleaning flag to true", flagWithSubfolder);
        assertFalse("Pattern without sub‑folder should set parent cleaning flag to false", flagWithoutSubfolder);
    }
}

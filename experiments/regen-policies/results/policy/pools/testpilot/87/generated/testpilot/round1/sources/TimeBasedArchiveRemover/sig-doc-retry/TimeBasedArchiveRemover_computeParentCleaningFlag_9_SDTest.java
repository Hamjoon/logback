package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: create a context required by FileNamePattern and RollingCalendar
        ContextBase context = new ContextBase();

        // Pattern that creates a sub‑folder (date token followed by a slash)
        FileNamePattern patternWithSubfolder = new FileNamePattern("logs/%d{yyyy-MM-dd}/app.log", context);
        // Pattern that does NOT create a sub‑folder (date token is part of the file name)
        FileNamePattern patternWithoutSubfolder = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", context);

        // Create RollingCalendar instances required by the TimeBasedArchiveRemover constructor
        RollingCalendar rcWithSubfolder = new RollingCalendar(patternWithSubfolder, context);
        RollingCalendar rcWithoutSubfolder = new RollingCalendar(patternWithoutSubfolder, context);

        // Create the remover instances
        TimeBasedArchiveRemover removerWithSubfolder = new TimeBasedArchiveRemover(patternWithSubfolder, rcWithSubfolder);
        TimeBasedArchiveRemover removerWithoutSubfolder = new TimeBasedArchiveRemover(patternWithoutSubfolder, rcWithoutSubfolder);

        // Act
        boolean flagWithSubfolder = removerWithSubfolder.computeParentCleaningFlag(patternWithSubfolder);
        boolean flagWithoutSubfolder = removerWithoutSubfolder.computeParentCleaningFlag(patternWithoutSubfolder);

        // Assert
        assertTrue("Pattern with a sub‑folder should yield true", flagWithSubfolder);
        assertFalse("Pattern without a sub‑folder should yield false", flagWithoutSubfolder);
    }
}

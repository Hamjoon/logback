package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will act as the archive directory
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // create files that match the pattern and one that does not
            File matchingFile1 = Files.createFile(tempDir.resolve("test-2023-01-01.log")).toFile();
            File matchingFile2 = Files.createFile(tempDir.resolve("test-2023-01-02.log")).toFile();
            File nonMatchingFile = Files.createFile(tempDir.resolve("other-2023-01-01.log")).toFile();

            // configure the file name pattern used by the remover
            // pattern: test-%d{yyyy-MM-dd}.log
            FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
            // RollingCalendar must be supplied – the pattern part is the date format
            RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

            // instantiate the remover with the required constructor arguments
            SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover(fnp, rc);

            // inject the parent directory via reflection (the field is private in the superclass)
            Field parentDirField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("parentDir");
            parentDirField.setAccessible(true);
            parentDirField.set(remover, tempDir.toFile());

            // ----- act -----------------------------------------------------------
            // ask for files belonging to the period 2023‑01‑01
            Instant instant = Instant.parse("2023-01-01T00:00:00Z");
            File[] filesInPeriod = remover.getFilesInPeriod(instant);

            // ----- assert --------------------------------------------------------
            assertNotNull("Result must not be null", filesInPeriod);
            // only the file that matches the date 2023‑01‑01 should be returned
            assertEquals("Exactly one file should be returned", 1, filesInPeriod.length);
            assertEquals("Returned file name is unexpected",
                    matchingFile1.getName(),
                    filesInPeriod[0].getName());
        } finally {
            // clean up the temporary directory and its contents
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}

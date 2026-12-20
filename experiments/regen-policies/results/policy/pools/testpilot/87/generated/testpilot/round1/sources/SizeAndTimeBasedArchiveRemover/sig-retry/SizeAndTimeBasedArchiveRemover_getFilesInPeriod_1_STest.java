package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_STest {

    @Test
    public void testGetFilesInPeriod() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will act as the rolling file directory
        File tempDir = Files.createTempDirectory("logback-test-").toFile();
        tempDir.deleteOnExit();

        // files for two different dates (2023‑01‑01 and 2023‑01‑02)
        File f1 = new File(tempDir, "log-2023-01-01.0.log");
        File f2 = new File(tempDir, "log-2023-01-01.1.log");
        File f3 = new File(tempDir, "log-2023-01-02.0.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // pattern that SizeAndTimeBasedArchiveRemover understands
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";

        // mock a Logback Context – the remover only needs it for the FileNamePattern
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // mock a RollingCalendar – the remover only needs it for date calculations
        RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);
        // make the mock behave like a real calendar for the period we are testing
        // (the implementation of getFilesInPeriod only uses the pattern, so a simple mock is enough)

        // expose the protected method via an anonymous subclass
        SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern,
                                                                                  mockCalendar,
                                                                                  tempDir) {
            @Override
            public File[] getFilesInPeriod(Instant instant) {
                return super.getFilesInPeriod(instant);
            }
        };

        // the instant representing the start of 2023‑01‑01 in UTC
        Instant instantOfPeriod = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // ----- act -----------------------------------------------------------
        File[] filesInPeriod = remover.getFilesInPeriod(instantOfPeriod);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Result must not be null", filesInPeriod);
        // we expect exactly the two files that belong to 2023‑01‑01
        assertEquals("Exactly two files should be returned for the given period", 2, filesInPeriod.length);
        // verify that the returned files are the ones we created for that date
        assertTrue("File f1 should be present", containsFile(filesInPeriod, f1));
        assertTrue("File f2 should be present", containsFile(filesInPeriod, f2));
        assertFalse("File f3 must not be present", containsFile(filesInPeriod, f3));

        // clean up (in case the test runner does not delete the temp directory)
        f1.delete();
        f2.delete();
        f3.delete();
        tempDir.delete();
    }

    /** Helper that checks whether an array of Files contains a given File (by absolute path). */
    private static boolean containsFile(File[] array, File target) {
        for (File f : array) {
            if (f.getAbsolutePath().equals(target.getAbsolutePath())) {
                return true;
            }
        }
        return false;
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // --------------------------------------------------------------
        // 1. create a temporary directory and some test files
        // --------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar-test-");
        File dir = tempDir.toFile();
        dir.deleteOnExit();

        // Files that belong to 2023‑08‑01
        File f1 = new File(dir, "log-2023-08-01.0.log");
        File f2 = new File(dir, "log-2023-08-01.1.log");
        // File that belongs to another day
        File f3 = new File(dir, "log-2023-08-02.0.log");

        // create the files on disk
        assertTrue("could not create f1", f1.createNewFile());
        assertTrue("could not create f2", f2.createNewFile());
        assertTrue("could not create f3", f3.createNewFile());

        // --------------------------------------------------------------
        // 2. configure a TimeBasedArchiveRemover instance
        // --------------------------------------------------------------
        // mock a Context (required by the base class and by FileNamePattern)
        Context mockContext = Mockito.mock(Context.class);

        // pattern must contain the absolute directory so the remover looks in the right place
        // %d{yyyy-MM-dd} is the date part, %i is the index part
        String pattern = dir.getAbsolutePath() + File.separator + "log-%d{yyyy-MM-dd}.%i.log";

        // FileNamePattern and RollingCalendar are required constructor arguments
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern);

        // create the remover with the required constructor arguments
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(mockContext);          // needed because the class extends ContextAwareBase

        // initialise the remover – the start() method is protected, so we invoke it via reflection
        Method startMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("start");
        startMethod.setAccessible(true);
        startMethod.invoke(remover);

        // --------------------------------------------------------------
        // 3. invoke the protected getFilesInPeriod(Instant) method
        // --------------------------------------------------------------
        Method getFilesMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        getFilesMethod.setAccessible(true);

        // Instant representing 2023‑08‑01 00:00:00 UTC (the period we want to clean)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Instant instantOfPeriod = zdt.toInstant();

        File[] filesInPeriod = (File[]) getFilesMethod.invoke(remover, instantOfPeriod);

        // --------------------------------------------------------------
        // 4. verify the result
        // --------------------------------------------------------------
        assertNotNull("Result must not be null", filesInPeriod);
        assertEquals("Exactly two files should be returned", 2, filesInPeriod.length);

        Set<String> returned = new HashSet<>();
        for (File f : filesInPeriod) {
            returned.add(f.getAbsolutePath());
        }

        assertTrue("File f1 should be returned", returned.contains(f1.getAbsolutePath()));
        assertTrue("File f2 should be returned", returned.contains(f2.getAbsolutePath()));
        assertFalse("File f3 must NOT be returned", returned.contains(f3.getAbsolutePath()));

        // --------------------------------------------------------------
        // 5. clean up
        // --------------------------------------------------------------
        f1.delete();
        f2.delete();
        f3.delete();
        dir.delete();
    }
}

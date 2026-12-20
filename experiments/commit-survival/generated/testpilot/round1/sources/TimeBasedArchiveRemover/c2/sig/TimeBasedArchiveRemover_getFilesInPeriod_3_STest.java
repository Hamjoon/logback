package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- 1. create a temporary directory and some test files -----
        Path tempDir = Files.createTempDirectory("tbar-test-");
        File dir = tempDir.toFile();
        dir.deleteOnExit();

        // Files that belong to 2023‑08‑01
        File f1 = new File(dir, "log-2023-08-01.0.log");
        File f2 = new File(dir, "log-2023-08-01.1.log");
        // File that belongs to another day
        File f3 = new File(dir, "log-2023-08-02.0.log");

        // create the files on disk
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // ----- 2. configure a TimeBasedArchiveRemover instance -----
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // mock a Context (required by the base class)
        Context mockContext = Mockito.mock(Context.class);
        remover.setContext(mockContext);

        // pattern must contain the absolute directory so the remover looks in the right place
        // %d{yyyy-MM-dd} is the date part, %i is the index part
        String pattern = dir.getAbsolutePath() + File.separator + "log-%d{yyyy-MM-dd}.%i.log";
        remover.setFileNamePattern(pattern);

        // initialise the remover (normally start() would be called by the framework)
        // we only need the internal state that setFileNamePattern builds
        Method startMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("start");
        startMethod.setAccessible(true);
        startMethod.invoke(remover);

        // ----- 3. invoke the protected getFilesInPeriod(Instant) method -----
        Method getFilesMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        getFilesMethod.setAccessible(true);

        // Instant representing 2023‑08‑01 00:00:00 UTC (the period we want to clean)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Instant instantOfPeriod = zdt.toInstant();

        File[] filesInPeriod = (File[]) getFilesMethod.invoke(remover, instantOfPeriod);

        // ----- 4. verify the result -----
        assertNotNull("Result must not be null", filesInPeriod);
        // we expect exactly the two files that match the 2023‑08‑01 date
        assertEquals("Exactly two files should be returned", 2, filesInPeriod.length);

        // turn the array into a set of absolute paths for easy comparison
        java.util.Set<String> returned = new java.util.HashSet<>();
        for (File f : filesInPeriod) {
            returned.add(f.getAbsolutePath());
        }

        assertTrue("File f1 should be returned", returned.contains(f1.getAbsolutePath()));
        assertTrue("File f2 should be returned", returned.contains(f2.getAbsolutePath()));
        assertFalse("File f3 must NOT be returned", returned.contains(f3.getAbsolutePath()));

        // ----- 5. clean up -----
        f1.delete();
        f2.delete();
        f3.delete();
        dir.delete();
    }
}

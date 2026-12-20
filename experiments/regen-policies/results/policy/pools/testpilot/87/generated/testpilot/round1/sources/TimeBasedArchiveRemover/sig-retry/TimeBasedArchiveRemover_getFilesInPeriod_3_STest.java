package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will hold the test log files
        Path tempDir = Files.createTempDirectory("tbar_test");
        tempDir.toFile().deleteOnExit();

        // pattern that points to the temporary directory and uses a daily date token
        // e.g. /tmp/.../log-2023-01-01.txt
        String pattern = tempDir.toAbsolutePath().toString()
                + File.separator + "log-%d{yyyy-MM-dd}.txt";

        // --------------------------------------------------------------------
        // The version of Logback used in the execution environment requires a
        // constructor with (FileNamePattern, RollingCalendar).  We therefore
        // create a dummy instance via that constructor and then inject the
        // real FileNamePattern using reflection.
        // --------------------------------------------------------------------
        // 1) create a dummy FileNamePattern (the actual pattern will be injected later)
        FileNamePattern dummyFnp = new FileNamePattern("", new ContextBase());

        // 2) create a dummy RollingCalendar – the class has a protected no‑arg
        //    constructor, so we obtain it via reflection.
        RollingCalendar dummyRc;
        try {
            // try the protected no‑arg constructor (available in recent Logback versions)
            dummyRc = RollingCalendar.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // fallback – use the public constructor that accepts a null policy
            dummyRc = RollingCalendar.class.getDeclaredConstructor(
                    ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy.class)
                    .newInstance((Object) null);
        }

        // 3) instantiate the remover with the dummy arguments
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyFnp, dummyRc);

        // 4) inject the real FileNamePattern (the one that matches our files)
        Field fnpField = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        fnpField.set(remover, new FileNamePattern(pattern, new ContextBase()));

        // 5) (optional) inject the context – some Logback components expect it
        remover.setContext(new ContextBase());

        // create three files, each belonging to a different day
        Files.createFile(tempDir.resolve("log-2023-01-01.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-02.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-03.txt"));

        // the instant we want to query – any instant on 2023‑01‑02 should map to that day
        Instant instantOfInterest = ZonedDateTime.of(
                2023, 1, 2, 12, 0, 0, 0, ZoneId.systemDefault()
        ).toInstant();

        // ----- act -----------------------------------------------------------
        File[] filesInPeriod = remover.getFilesInPeriod(instantOfInterest);

        // ----- assert --------------------------------------------------------
        assertNotNull("Returned array must not be null", filesInPeriod);
        assertEquals("Exactly one file should belong to the requested period",
                1, filesInPeriod.length);
        assertTrue("Returned file must be the one for 2023-01-02",
                filesInPeriod[0].getName().equals("log-2023-01-02.txt"));
    }
}

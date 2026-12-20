package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrp;
    private File tempDir;

    /** -----------------------------------------------------------------
     *  Helper methods to manipulate private / package‑private state
     *  ----------------------------------------------------------------- */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = getField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = getField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field getField(Class<?> clazz, String name) throws Exception {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** -----------------------------------------------------------------
     *  Set up a minimal TimeBasedRollingPolicy with a sensible pattern.
     *  ----------------------------------------------------------------- */
    @Before
    public void setUp() throws Exception {
        // temporary directory for file‑system based tests
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "SizeAndTimeBasedFNATPTest_" + System.nanoTime());
        assertTrue(tempDir.mkdir());

        // Create a concrete TimeBasedRollingPolicy instance.
        // The real class in Logback is not abstract, therefore we can instantiate it directly.
        tbrp = new TimeBasedRollingPolicy<>();

        // initialise the pattern – it contains both %d (date) and %i (integer) tokens
        String patternStr = "%d{yyyy-MM-dd}.%i.log";
        FileNamePattern pattern = new FileNamePattern(patternStr);
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternStr", patternStr);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);
        setField(tbrp, "compressionMode", CompressionMode.NONE);
        setField(tbrp, "parentsRawFileProperty", null);
        setField(tbrp, "rc", new RollingCalendar());

        // Attach the policy to the rolling policy
        policy = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** -----------------------------------------------------------------
     *  1. start() must fail when maxFileSize is not set.
     *  ----------------------------------------------------------------- */
    @Test
    public void startFailsWhenMaxFileSizeMissing() throws Exception {
        // maxFileSize is deliberately left null
        policy.start();

        // the internal "started" flag should stay false
        boolean started = (boolean) getField(policy, "started");
        assertFalse("Policy should not be started when maxFileSize is missing", started);

        // an error should have been recorded
        Context ctx = (Context) getField(policy, "context");
        StatusManager sm = ctx.getStatusManager();
        List<Status> errors = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getLevel() == Status.ERROR) {
                errors.add(s);
            }
        }
        assertThat(errors, hasItem(hasProperty("message", containsString("maxFileSize property is mandatory"))));
    }

    /** -----------------------------------------------------------------
     *  2. start() must fail when the pattern lacks an integer token.
     *  ----------------------------------------------------------------- */
    @Test
    public void startFailsWhenIntegerTokenMissing() throws Exception {
        // pattern without %i token
        String patternStr = "%d{yyyy-MM-dd}.log";
        FileNamePattern pattern = new FileNamePattern(patternStr);
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternStr", patternStr);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);

        // provide a valid maxFileSize – otherwise the error would be about the missing size
        policy.setMaxFileSize(FileSize.valueOf("10KB"));

        policy.start();

        boolean started = (boolean) getField(policy, "started");
        assertFalse("Policy should not be started when integer token is missing", started);

        Context ctx = (Context) getField(policy, "context");
        StatusManager sm = ctx.getStatusManager();
        boolean found = false;
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getMessage().contains(SizeAndTimeBasedFNATP.MISSING_INT_TOKEN)) {
                found = true;
                break;
            }
        }
        assertTrue("Expected error about missing integer token", found);
    }

    /** -----------------------------------------------------------------
     *  3. computeCurrentPeriodsHighestCounterValue – no matching files.
     *  ----------------------------------------------------------------- */
    @Test
    public void computeCurrentPeriodsHighestCounterValue_NoFiles() throws Exception {
        // Ensure the directory is empty
        assertEquals(0, tempDir.list().length);

        // Simulate a period where the stem regex would match files in the temp directory
        setField(policy, "currentPeriodsCounter", 5);
        setField(policy, "tbrp", tbrp);
        setField(policy, "dateInCurrentPeriod", Instant.now());

        // The stem regex is derived from the pattern; we can reuse the helper method in the class
        String regex = ((FileNamePattern) getField(tbrp, "fileNamePattern")).toRegexForFixedDate(Instant.now());
        String stemRegex = FileFilterUtil.afterLastSlash(regex);

        // invoke the package‑private method
        policy.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getField(policy, "currentPeriodsCounter");
        assertEquals("When no files match, counter must be reset to 0", 0, counter);
    }

    /** -----------------------------------------------------------------
     *  4. computeCurrentPeriodsHighestCounterValue – files present.
     *  ----------------------------------------------------------------- */
    @Test
    public void computeCurrentPeriodsHighestCounterValue_WithFiles() throws Exception {
        // create two files that match the pattern: 2021-01-01.0.log and 2021-01-01.2.log
        String baseName = "2021-01-01.";
        new File(tempDir, baseName + "0.log").createNewFile();
        new File(tempDir, baseName + "2.log").createNewFile();

        // switch the rolling policy to point to the temporary directory
        setField(tbrp, "fileNamePattern", new FileNamePattern("%d{yyyy-MM-dd}.%i.log"));
        setField(tbrp, "fileNamePatternWithoutCompSuffix", new FileNamePattern("%d{yyyy-MM-dd}.%i.log"));
        setField(tbrp, "compressionMode", CompressionMode.GZ); // non‑NONE forces ++

        // simulate a date that matches the created files
        Instant fixedInstant = Instant.parse("2021-01-01T00:00:00Z");
        setField(policy, "dateInCurrentPeriod", fixedInstant);
        setField(policy, "tbrp", tbrp);
        setField(policy, "currentPeriodsCounter", 0);

        String regex = ((FileNamePattern) getField(tbrp, "fileNamePattern")).toRegexForFixedDate(fixedInstant);
        String stemRegex = FileFilterUtil.afterLastSlash(regex);

        // invoke the method
        policy.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getField(policy, "currentPeriodsCounter");
        // highest counter is 2, compression mode is not NONE → should be incremented to 3
        assertEquals("Counter should be highest+1 when compression is enabled", 3, counter);
    }

    /** -----------------------------------------------------------------
     *  5. isTriggeringEvent – time based rollover.
     *  ----------------------------------------------------------------- */
    @Test
    public void isTriggeringEvent_TimeBasedRollover() throws Exception {
        // configure a max size (required for start) and start the policy
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.start();

        // set next check to a time in the past so that time‑based rollover triggers
        long now = System.currentTimeMillis();
        setField(policy, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(now - 1000));
        setField(policy, "dateInCurrentPeriod", Instant.ofEpochMilli(now - 5000));
        setField(policy, "currentPeriodsCounter", 7);

        // invoke
        boolean triggered = policy.isTriggeringEvent(null, new Object());

        assertTrue("Time based rollover must trigger", triggered);

        // after a time‑based rollover the counter is reset to 0
        int counter = (int) getField(policy, "currentPeriodsCounter");
        assertEquals("Counter should be reset after time based rollover", 0, counter);

        // elapsedPeriodsFileName must be set (non‑null)
        String elapsed = (String) getField(policy, "elapsedPeriodsFileName");
        assertNotNull("elapsedPeriodsFileName must be set after rollover", elapsed);
    }

    /** -----------------------------------------------------------------
     *  6. isTriggeringEvent – size based rollover when file exceeds limit.
     *  ----------------------------------------------------------------- */
    @Test
    public void isTriggeringEvent_SizeBasedRolloverWhenFileTooLarge() throws Exception {
        // set a tiny max size so that any real file exceeds it
        policy.setMaxFileSize(FileSize.valueOf("1B"));
        policy.start();

        // make the next check far in the future so that time based part does NOT fire
        long future = System.currentTimeMillis() + 10_000;
        setField(policy, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(future));
        setField(policy, "dateInCurrentPeriod", Instant.now());
        setField(policy, "currentPeriodsCounter", 4);

        // create a temporary file with some content (size > 1 byte)
        File activeFile = new File(tempDir, "active.log");
        try (FileOutputStream fos = new FileOutputStream(activeFile)) {
            fos.write("exceeds".getBytes());
        }

        boolean triggered = policy.isTriggeringEvent(activeFile, new Object());

        assertTrue("Size based rollover must trigger when file exceeds maxFileSize", triggered);

        // counter should have been incremented
        int counter = (int) getField(policy, "currentPeriodsCounter");
        assertEquals("Counter should be incremented after size based rollover", 5, counter);
    }

    /** -----------------------------------------------------------------
     *  7. isTriggeringEvent – size based does NOT trigger when gate says “too soon”.
     *  ----------------------------------------------------------------- */
    @Test
    public void isTriggeringEvent_SizeBasedTooSoonGate() throws Exception {
        // configure a max size and a check increment of 5 seconds
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.setCheckIncrement(Duration.buildBySeconds(5));
        policy.start();

        // keep next check far in the future
        long future = System.currentTimeMillis() + 10_000;
        setField(policy, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(future));
        setField(policy, "dateInCurrentPeriod", Instant.now());
        setField(policy, "currentPeriodsCounter", 2);

        // create a file that is larger than the limit
        File activeFile = new File(tempDir, "large.log");
        try (FileOutputStream fos = new FileOutputStream(activeFile)) {
            fos.write(new byte[20_000]); // 20KB
        }

        // first call – should be allowed (gate not “too soon” yet)
        boolean first = policy.isTriggeringEvent(activeFile, new Object());
        assertTrue("First size‑based check should trigger", first);

        // second call immediately – gate should block the check
        // reset the counter to a known value to see that it does NOT change
        setField(policy, "currentPeriodsCounter", 2);
        boolean second = policy.isTriggeringEvent(activeFile, new Object());
        assertFalse("Second size‑based check should be blocked by SimpleInvocationGate", second);

        int counterAfterSecond = (int) getField(policy, "currentPeriodsCounter");
        assertEquals("Counter must stay unchanged when gate blocks the check", 2, counterAfterSecond);
    }

    /** -----------------------------------------------------------------
     *  8. checkSizeBasedTrigger – activeFile is null → false and warning logged.
     *  ----------------------------------------------------------------- */
    @Test
    public void checkSizeBasedTrigger_ActiveFileNull() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.start();

        // make sure the gate permits the check
        setField(policy, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE));
        setField(policy, "dateInCurrentPeriod", Instant.now());

        // invoke via reflection (method is private)
        java.lang.reflect.Method m = SizeAndTimeBasedFNATP.class.getDeclaredMethod(
                "checkSizeBasedTrigger", File.class, long.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(policy, null, System.currentTimeMillis());

        assertFalse("checkSizeBasedTrigger must return false when activeFile is null", result);

        // verify that a warning was recorded
        Context ctx = (Context) getField(policy, "context");
        StatusManager sm = ctx.getStatusManager();
        boolean warned = false;
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getLevel() == Status.WARN && s.getMessage().contains("activeFile == null")) {
                warned = true;
                break;
            }
        }
        assertTrue("A warning about a null activeFile must be logged", warned);
    }

    /** -----------------------------------------------------------------
     *  9. Getter / Setter for checkIncrement and maxFileSize work as expected.
     *  ----------------------------------------------------------------- */
    @Test
    public void gettersAndSetters() {
        Duration d = Duration.buildByMinutes(2);
        policy.setCheckIncrement(d);
        assertSame("Getter should return the same Duration that was set", d, policy.getCheckIncrement());

        FileSize fs = FileSize.valueOf("5KB");
        policy.setMaxFileSize(fs);
        // use reflection to read the private field
        try {
            FileSize internal = (FileSize) getField(policy, "maxFileSize");
            assertSame("Internal maxFileSize should match the one set via setter", fs, internal);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATPTest {

    private static final long ONE_KB = 1024L;

    /** Helper to set private / protected fields via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                f = c.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy of " + target.getClass());
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Minimal subclass that makes the protected method computeCurrentPeriodsHighestCounterValue
     *  and the protected method getCurrentPeriodsFileNameWithoutCompressionSuffix public for testing. */
    private static class TestableFNATP extends SizeAndTimeBasedFNATP<Object> {
        private final String fixedFileName;

        TestableFNATP(String fixedFileName) {
            super(Usage.EMBEDDED); // use EMBEDDED to avoid deprecation warnings
            this.fixedFileName = fixedFileName;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return fixedFileName;
        }

        public void invokeComputeCurrentPeriodsHighestCounterValue(String stemRegex) {
            computeCurrentPeriodsHighestCounterValue(stemRegex);
        }
    }

    /** Minimal stub for TimeBasedRollingPolicy that only provides the fields used by the
     *  methods under test. */
    private static class StubRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        // expose the fields we need to manipulate
        public CompressionMode compressionMode = CompressionMode.NONE;
        private String parentsRawFileProperty = null;

        @Override
        public String getParentsRawFileProperty() {
            return parentsRawFileProperty;
        }

        public void setParentsRawFileProperty(String value) {
            this.parentsRawFileProperty = value;
        }

        // the pattern used for naming files (without compression suffix)
        public FileNamePattern fileNamePatternWithoutCompSuffix;

        @Override
        public void start() {
            // no‑op – we do not need the full start logic for these tests
        }
    }

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = File.createTempFile("fnapTest", "dir");
        if (!tempDir.delete() || !tempDir.mkdir()) {
            throw new IOException("Could not create temp directory");
        }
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

    @Test
    public void testCheckIncrementGetterSetter() {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        assertNull(fnatp.getCheckIncrement());

        Duration inc = Duration.buildByMilliseconds(500);
        fnatp.setCheckIncrement(inc);
        assertEquals(inc, fnatp.getCheckIncrement());
    }

    @Test
    public void testSetMaxFileSize() {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        assertNull(fnatp.maxFileSize);

        FileSize size = new FileSize(10 * ONE_KB);
        fnatp.setMaxFileSize(size);
        assertEquals(size, fnatp.maxFileSize);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_NoMatchingFiles() throws Exception {
        // The file name we report does not exist – the directory will be empty.
        String fakeFileName = new File(tempDir, "nonexistent.log").getAbsolutePath();
        TestableFNATP fnatp = new TestableFNATP(fakeFileName);

        // No files in the directory → counter must be 0
        fnatp.invokeComputeCurrentPeriodsHighestCounterValue(".*"); // stem regex that matches everything
        assertEquals(0, fnatp.currentPeriodsCounter);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_WithMatchingFiles() throws Exception {
        // Create files log.1, log.3, log.7 in the temporary directory
        new File(tempDir, "log.1").createNewFile();
        new File(tempDir, "log.3").createNewFile();
        new File(tempDir, "log.7").createNewFile();

        String fakeFileName = new File(tempDir, "log.log").getAbsolutePath();
        TestableFNATP fnatp = new TestableFNATP(fakeFileName);

        // The stem regex extracts the numeric part after "log."
        String stemRegex = "log\\.(\\d+)";
        fnatp.invokeComputeCurrentPeriodsHighestCounterValue(stemRegex);
        // Highest counter among the created files is 7
        assertEquals(7, fnatp.currentPeriodsCounter);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_WithCompressionModeIncrement() throws Exception {
        // Create files log.2 and log.4
        new File(tempDir, "log.2").createNewFile();
        new File(tempDir, "log.4").createNewFile();

        String fakeFileName = new File(tempDir, "log.log").getAbsolutePath();
        TestableFNATP fnatp = new TestableFNATP(fakeFileName);

        // Prepare a stub rolling policy with compression mode GZ (which forces the ++)
        StubRollingPolicy<Object> stubPolicy = new StubRollingPolicy<>();
        stubPolicy.compressionMode = CompressionMode.GZ; // force increment branch
        setField(fnatp, "tbrp", stubPolicy);

        String stemRegex = "log\\.(\\d+)";
        fnatp.invokeComputeCurrentPeriodsHighestCounterValue(stemRegex);
        // Highest found is 4, then increment because compressionMode != NONE
        assertEquals(5, fnatp.currentPeriodsCounter);
    }

    @Test
    public void testIsTriggeringEvent_SizeBasedTrigger() throws Exception {
        // Prepare a temporary file whose size exceeds the limit
        File activeFile = new File(tempDir, "active.log");
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(activeFile)) {
            // write 2 KB
            byte[] data = new byte[(int) (2 * ONE_KB)];
            fos.write(data);
        }

        // Build the FNATP instance
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.EMBEDDED);
        // set maxFileSize to 1 KB so the active file is larger
        fnatp.setMaxFileSize(new FileSize(ONE_KB));

        // Set a zero‑increment SimpleInvocationGate so the gate never blocks
        fnatp.setCheckIncrement(Duration.buildByMilliseconds(0));

        // Prepare a stub rolling policy with a dummy FileNamePattern that returns a constant name
        StubRollingPolicy<Object> stubPolicy = new StubRollingPolicy<>();
        // dummy pattern – we only need the method to return a deterministic string
        FileNamePattern dummyPattern = new FileNamePattern("%d{yyyy-MM-dd}.log", new RollingCalendar()) {
            @Override
            public String convertMultipleArguments(Instant instant, int counter) {
                return "dummy-" + counter + ".log";
            }
        };
        stubPolicy.fileNamePatternWithoutCompSuffix = dummyPattern;
        stubPolicy.compressionMode = CompressionMode.NONE;
        setField(fnatp, "tbrp", stubPolicy);

        // Initialise the atomicNextCheck to a far future value so the time‑based branch is not taken
        setField(fnatp, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE));

        // dateInCurrentPeriod must be non‑null; set it to now
        setField(fnatp, "dateInCurrentPeriod", Instant.now());

        // currentPeriodsCounter starts at 0
        fnatp.currentPeriodsCounter = 0;

        // Invoke the method – we expect a size‑based trigger (true)
        boolean triggered = fnatp.isTriggeringEvent(activeFile, new Object());

        assertTrue("Expected size based trigger to be true", triggered);
        // Verify that the elapsedPeriodsFileName has been populated by the size branch
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertNotNull("elapsedPeriodsFileName should have been set", elapsed);
        assertTrue("elapsed name should contain the dummy prefix", elapsed.startsWith("dummy-"));
        // After a size trigger the counter must have been incremented
        assertEquals(1, fnatp.currentPeriodsCounter);
    }

    @Test
    public void testIsTriggeringEvent_TimeBasedTriggerResetsCounter() throws Exception {
        // Prepare a dummy active file (size does not matter)
        File activeFile = new File(tempDir, "active.log");
        activeFile.createNewFile();

        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.EMBEDDED);
        fnatp.setMaxFileSize(new FileSize(ONE_KB * 10)); // any size

        // Stub rolling policy with dummy pattern
        StubRollingPolicy<Object> stubPolicy = new StubRollingPolicy<>();
        FileNamePattern dummyPattern = new FileNamePattern("%d{yyyy-MM-dd}.log", new RollingCalendar()) {
            @Override
            public String convertMultipleArguments(Instant instant, int counter) {
                return "time-" + counter + ".log";
            }
        };
        stubPolicy.fileNamePatternWithoutCompSuffix = dummyPattern;
        stubPolicy.compressionMode = CompressionMode.NONE;
        setField(fnatp, "tbrp", stubPolicy);

        // Simulate that the next check time is already passed
        setField(fnatp, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(0L));
        // Set currentPeriodsCounter to a non‑zero value to verify it is reset
        fnatp.currentPeriodsCounter = 42;
        // Set dateInCurrentPeriod to a known instant
        Instant now = Instant.now();
        setField(fnatp, "dateInCurrentPeriod", now);

        // Trigger
        boolean triggered = fnatp.isTriggeringEvent(activeFile, new Object());

        assertTrue("Time based trigger should be true", triggered);
        // After time based trigger the counter must be reset to 0
        assertEquals(0, fnatp.currentPeriodsCounter);
        // The elapsedPeriodsFileName must reflect the time based name (counter was 0 at time of conversion)
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertEquals("time-0.log", elapsed);
    }
}

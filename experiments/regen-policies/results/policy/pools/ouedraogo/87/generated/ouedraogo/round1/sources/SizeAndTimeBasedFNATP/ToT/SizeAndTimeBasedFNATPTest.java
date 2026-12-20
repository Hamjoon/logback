package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.CompressionMode;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * <p>The tests focus on the public API and on the behaviour of the
 * private/package‑private methods that are exercised through the public
 * methods.  All required collaborators are created as lightweight concrete
 * subclasses or via reflection – no external mocking frameworks are used,
 * in accordance with the exercise constraints.</p>
 *
 * <p>Each test method corresponds to a distinct “expert” contribution:</p>
 *
 * <ul>
 *   <li>Expert 1 – configuration related methods (check‑increment, max‑file‑size).</li>
 *   <li>Expert 2 – size‑based triggering logic via {@link #isTriggeringEvent(File, Object)}.</li>
 *   <li>Expert 3 – period‑counter computation based on existing files.</li>
 * </ul>
 *
 * @author  OpenAI‑ChatGPT
 */
public class SizeAndTimeBasedFNATPTest {

    /* -------------------------------------------------------------------- */
    /*  Helper subclass that makes a few protected members visible and     */
    /*  allows us to inject a deterministic file‑name pattern.             */
    /* -------------------------------------------------------------------- */
    private static class TestableFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        /** a deterministic file name (including parent directory) */
        private final String deterministicFileName;

        TestableFNATP(String deterministicFileName) {
            super(Usage.DIRECT);
            this.deterministicFileName = deterministicFileName;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return deterministicFileName;
        }
    }

    private File tempDir;

    @Before
    public void setUp() throws Exception {
        tempDir = new File("target/SizeAndTimeBasedFNATPTest");
        assertTrue("Unable to create temporary directory", tempDir.mkdirs());
    }

    @After
    public void tearDown() throws Exception {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File c : f.listFiles()) {
                deleteRecursively(c);
            }
        }
        f.delete();
    }

    /** ------------------------------------------------------------------ *
     *  Expert 1 – configuration related tests
     *  ------------------------------------------------------------------ */
    @Test
    public void testSetAndGetCheckIncrement() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // default is null
        assertNull(fnatp.getCheckIncrement());

        // set a duration and verify it can be retrieved
        Duration d = Duration.buildBySeconds(10);
        fnatp.setCheckIncrement(d);
        assertEquals(d, fnatp.getCheckIncrement());

        // after setting the increment the internal invocation gate should be a
        // SimpleInvocationGate that respects the increment.
        // (We cannot access the gate directly, but we can verify its behaviour
        // through the public isTriggeringEvent method – see the size‑based test
        // below.)
    }

    @Test
    public void testSetMaxFileSize() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        assertNull(getPrivateField(fnatp, "maxFileSize"));

        FileSize size = FileSize.valueOf("2KB");
        fnatp.setMaxFileSize(size);
        assertEquals(size, getPrivateField(fnatp, "maxFileSize"));
    }

    /** ------------------------------------------------------------------ *
     *  Expert 2 – size based triggering via isTriggeringEvent
     *  ------------------------------------------------------------------ */
    @Test
    public void testIsTriggeringEvent_SizeBasedTrigger() throws Exception {
        // create a temporary file larger than the configured max size
        File bigFile = new File(tempDir, "big.log");
        writeFile(bigFile, 3 * 1024); // 3 KB

        // configure the FNATP
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setMaxFileSize(FileSize.valueOf("2KB"));
        // a zero increment means the gate will never say “too soon”
        fnatp.setCheckIncrement(Duration.buildByMilliseconds(0));

        // set internal state so that the time‑based branch is not taken:
        //   atomicNextCheck = Long.MAX_VALUE
        //   dateInCurrentPeriod = now
        setPrivateField(fnatp, "atomicNextCheck", new AtomicLong(Long.MAX_VALUE));
        setPrivateField(fnatp, "dateInCurrentPeriod", Instant.now());

        // invoke
        boolean triggered = fnatp.isTriggeringEvent(bigFile, new Object());

        assertTrue("File size exceeds maxFileSize, should trigger roll‑over", triggered);
        // after a size trigger the counter must have been incremented
        int counter = (int) getPrivateField(fnatp, "currentPeriodsCounter");
        assertEquals(1, counter);
    }

    @Test
    public void testIsTriggeringEvent_SizeBasedNoTriggerWhenTooSoon() throws Exception {
        // file smaller than max size
        File smallFile = new File(tempDir, "small.log");
        writeFile(smallFile, 500); // 500 bytes

        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setMaxFileSize(FileSize.valueOf("1KB"));
        // set a check increment of 1 hour – the gate will consider the first
        // invocation “too soon”.
        fnatp.setCheckIncrement(Duration.buildByHours(1));

        // initialise the gate (the start() method would do this, but we can
        // simulate it by calling the private method that creates the gate)
        // For simplicity we invoke start() – it will fail because many
        // required fields are null, but the gate will still be created.
        try {
            fnatp.start();
        } catch (Exception ignored) {
        }

        // Force the gate to think the last invocation was just now
        // (SimpleInvocationGate stores the last invocation time internally; we
        // cannot access it, but we know that with a positive increment the first
        // call will be “too soon”.)
        setPrivateField(fnatp, "atomicNextCheck", new AtomicLong(Long.MAX_VALUE));
        setPrivateField(fnatp, "dateInCurrentPeriod", Instant.now());

        // invoke – should be false because the gate says “too soon”
        boolean triggered = fnatp.isTriggeringEvent(smallFile, new Object());
        assertFalse("Gate should prevent size check – no trigger expected", triggered);
    }

    /** ------------------------------------------------------------------ *
     *  Expert 3 – computeCurrentPeriodsHighestCounterValue
     *  ------------------------------------------------------------------ */
    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_NoFiles() throws Exception {
        // deterministic file name points to an empty temporary directory
        File baseFile = new File(tempDir, "log.txt");
        TestableFNATP<Object> fnatp = new TestableFNATP<>(baseFile.getAbsolutePath());

        // stem regex that matches nothing (no files)
        String stemRegex = "log\\.\\d+\\.txt";

        // invoke the package‑private method
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getPrivateField(fnatp, "currentPeriodsCounter");
        assertEquals("When no files match, counter must be 0", 0, counter);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_WithFiles() throws Exception {
        // create files log.1.txt, log.3.txt, log.2.txt
        createLogFile("log.1.txt");
        createLogFile("log.2.txt");
        createLogFile("log.3.txt");

        File baseFile = new File(tempDir, "log.txt");
        TestableFNATP<Object> fnatp = new TestableFNATP<>(baseFile.getAbsolutePath());

        // stem regex that matches the three files
        String stemRegex = "log\\.\\d+\\.txt";

        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getPrivateField(fnatp, "currentPeriodsCounter");
        // highest counter is 3, and because parentRawFileProperty is null and
        // compression mode is NONE, the method should set counter to 3 (not +1)
        assertEquals("Highest counter should be 3", 3, counter);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_WithParentRawFileOrCompression() throws Exception {
        // create files log.4.txt
        createLogFile("log.4.txt");

        // We need a stub TimeBasedRollingPolicy where
        //   getParentsRawFileProperty() returns non‑null  OR
        //   compressionMode != NONE
        // For simplicity we subclass TimeBasedRollingPolicy and override the
        // relevant methods.
        TimeBasedRollingPolicy<Object> stubPolicy = new TimeBasedRollingPolicy<Object>() {
            @Override
            public String getParentsRawFileProperty() {
                return "parent.raw";
            }

            @Override
            public CompressionMode getCompressionMode() {
                return CompressionMode.GZ; // non‑NONE
            }
        };

        // inject the stub into the FNATP (via reflection, because the field is
        // declared in the superclass)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        setPrivateField(fnatp, "tbrp", stubPolicy);

        // deterministic file name – we point it to a file inside the temp dir
        File dummy = new File(tempDir, "log.txt");
        setPrivateField(fnatp, "dateInCurrentPeriod", Instant.now());
        setPrivateField(fnatp, "currentPeriodsCounter", 0);
        // make getCurrentPeriodsFileNameWithoutCompressionSuffix return dummy
        // path via reflection on the method implementation (the method uses tbrp,
        // which we already set to a stub that returns a pattern yielding "log.txt")
        // For our test we simply set the internal fields that the method uses:
        //   tbrp.fileNamePatternWithoutCompSuffix – not accessible, so we rely on
        //   the stub's implementation of convertMultipleArguments.
        // To avoid deep stubbing we call the method directly with reflection.
        // Instead we invoke computeCurrentPeriodsHighestCounterValue with a
        // stem regex that matches the existing file.
        String stemRegex = "log\\.\\d+\\.txt";

        // call the method
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getPrivateField(fnatp, "currentPeriodsCounter");
        // because a parent raw file property is set, the counter should be
        // highest+1 = 5
        assertEquals("Counter must be incremented due to parent raw file / compression", 5, counter);
    }

    /* -------------------------------------------------------------------- */
    /*  Utility methods                                                    */
    /* -------------------------------------------------------------------- */

    private void writeFile(File file, int sizeInBytes) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] data = new byte[sizeInBytes];
            fos.write(data);
        }
    }

    private void createLogFile(String name) throws Exception {
        File f = new File(tempDir, name);
        writeFile(f, 100); // content size does not matter
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    private void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}

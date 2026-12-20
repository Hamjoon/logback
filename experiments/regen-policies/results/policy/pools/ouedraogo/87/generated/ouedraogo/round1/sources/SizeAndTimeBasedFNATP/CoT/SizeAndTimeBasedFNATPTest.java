package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.CompressionMode;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * The test class follows the steps required by the task:
 *
 * 1. List all public methods of {@code SizeAndTimeBasedFNATP}.
 * 2. Provide a basic test for each public method.
 * 3. Identify edge‑cases / exceptional situations.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Combine everything into a single test file.
 *
 * NOTE: The real Logback classes are fairly heavyweight.  To keep the tests
 * self‑contained and deterministic we create tiny concrete stubs for the
 * {@link TimeBasedRollingPolicy} and {@link FileNamePattern} classes.  These
 * stubs expose just enough behaviour for the policy under test to operate.
 * All other collaborators are used as‑is (e.g. {@link SimpleInvocationGate},
 * {@link FileSize}, {@link Duration}).
 */
public class SizeAndTimeBasedFNATPTest {

    /* --------------------------------------------------------------------- */
    /* 1. PUBLIC METHODS OF SizeAndTimeBasedFNATP<E> (declared in the class) */
    /* --------------------------------------------------------------------- */
    //   void start()
    //   Duration getCheckIncrement()
    //   void setCheckIncrement(Duration)
    //   String getCurrentPeriodsFileNameWithoutCompressionSuffix()
    //   void setMaxFileSize(FileSize)

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    private SizeAndTimeBasedFNATP<Object> policy;
    private DummyTimeBasedRollingPolicy dummyPolicy;
    private static final String DUMMY_PATTERN = "log-%d{yyyy-MM-dd}.%i";

    @Before
    public void setUp() throws Exception {
        // create the SizeAndTimeBasedFNATP instance (direct usage)
        policy = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);

        // create a very small dummy TimeBasedRollingPolicy – we only need the
        // fields that SizeAndTimeBasedFNATP touches.
        dummyPolicy = new DummyTimeBasedRollingPolicy();
        dummyPolicy.fileNamePattern = new FileNamePattern(DUMMY_PATTERN);
        dummyPolicy.fileNamePatternWithoutCompSuffix = new FileNamePattern(DUMMY_PATTERN);
        dummyPolicy.compressionMode = CompressionMode.NONE;
        dummyPolicy.setParentsRawFileProperty(null); // no parent raw file

        // inject the dummy rolling policy into the FNATP instance
        policy.setTimeBasedRollingPolicy(dummyPolicy);

        // initialise dateInCurrentPeriod to a fixed value so that the
        // filename generation is deterministic.
        long fixedNow = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();
        policy.setCurrentTime(fixedNow);
        // force the atomicNextCheck to a far‑future value so that time‑based
        // rollover is never triggered in the size‑based tests.
        setAtomicNextCheck(Long.MAX_VALUE);
    }

    /**
     * Helper that uses reflection to set the private {@code atomicNextCheck}
     * field defined in {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private void setAtomicNextCheck(long value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomic = (java.util.concurrent.atomic.AtomicLong) f.get(policy);
        atomic.set(value);
    }

    /* --------------------------------------------------------------------- */
    /* 2. BASIC TESTS FOR EACH PUBLIC METHOD                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetCheckIncrement() {
        Duration d = Duration.buildBySeconds(10);
        policy.setCheckIncrement(d);
        assertEquals(d, policy.getCheckIncrement());
    }

    @Test
    public void testSetMaxFileSize() {
        FileSize fs = new FileSize(1024L);
        policy.setMaxFileSize(fs);
        // there is no getter, we verify indirectly via size‑triggering logic
        assertTrue("maxFileSize must be stored", getPrivateField(policy, "maxFileSize") == fs);
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // The dummy FileNamePattern simply returns the pattern string when
        // convertMultipleArguments is called.
        String name = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // The expected name contains the date token resolved by the dummy
        // pattern – because our stub does not resolve date, we just check that
        // the returned string is non‑null and contains the pattern text.
        assertNotNull(name);
        assertTrue(name.contains("%d"));
        assertTrue(name.contains("%i"));
    }

    @Test
    public void testStartWithoutMaxFileSizeFails() throws Exception {
        // maxFileSize is deliberately NOT set – start() should record an error
        // and the policy must NOT become started.
        policy.start();
        assertFalse("Policy must not be started when maxFileSize is missing",
                policy.isStarted());
    }

    @Test
    public void testStartWithValidConfigurationSucceeds() throws Exception {
        // provide a maxFileSize and a pattern that contains both %d and %i tokens
        policy.setMaxFileSize(new FileSize(1024L));
        // the dummy policy already has a proper pattern (contains %d and %i)
        policy.start();
        assertTrue("Policy should start when configuration is valid", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 3. EDGE‑CASE / EXCEPTION TESTS                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsTriggeringEvent_SizeBased_ExceedsMaxFileSize() throws Exception {
        // configure size limit to 1 KB
        policy.setMaxFileSize(new FileSize(1024L));
        policy.start(); // ensure the policy is started and counters are init

        // create a temporary file larger than 1 KB
        File tmp = File.createTempFile("logback-test-", ".log");
        tmp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            byte[] data = new byte[2048]; // 2 KB
            out.write(data);
        }

        // invoke the triggering check – should return true because file is too big
        boolean triggered = policy.isTriggeringEvent(tmp, new Object());
        assertTrue("Trigger should fire when file size exceeds maxFileSize", triggered);
        // after a size‑based trigger the policy increments the counter
        int counter = (int) getPrivateField(policy, "currentPeriodsCounter");
        assertEquals(1, counter);
    }

    @Test
    public void testIsTriggeringEvent_SizeBased_UnderMaxFileSize() throws Exception {
        policy.setMaxFileSize(new FileSize(1024L));
        policy.start();

        // file smaller than the limit (512 bytes)
        File tmp = File.createTempFile("logback-test-", ".log");
        tmp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            byte[] data = new byte[512];
            out.write(data);
        }

        boolean triggered = policy.isTriggeringEvent(tmp, new Object());
        assertFalse("Trigger must NOT fire when file size is below maxFileSize", triggered);
    }

    @Test
    public void testIsTriggeringEvent_NullActiveFile() throws Exception {
        policy.setMaxFileSize(new FileSize(1024L));
        policy.start();

        boolean triggered = policy.isTriggeringEvent(null, new Object());
        assertFalse("Trigger must NOT fire when activeFile is null", triggered);
    }

    @Test
    public void testIsTriggeringEvent_NullMaxFileSize() throws Exception {
        // deliberately do NOT set maxFileSize
        policy.start();

        File tmp = File.createTempFile("logback-test-", ".log");
        tmp.deleteOnExit();

        boolean triggered = policy.isTriggeringEvent(tmp, new Object());
        assertFalse("Trigger must NOT fire when maxFileSize is null", triggered);
    }

    @Test
    public void testInvocationGate_PreventsFrequentChecks() throws Exception {
        // set a very small increment so that the gate thinks we are calling
        // too soon (increment = 1 hour)
        Duration inc = Duration.buildByHours(1);
        policy.setCheckIncrement(inc);
        policy.setMaxFileSize(new FileSize(1024L));
        policy.start();

        // first call – should be allowed
        File tmp = File.createTempFile("logback-test-", ".log");
        tmp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(new byte[2048]); // exceed size
        }
        boolean first = policy.isTriggeringEvent(tmp, new Object());
        assertTrue(first);

        // second call immediately – gate should block because not enough time passed
        boolean second = policy.isTriggeringEvent(tmp, new Object());
        assertFalse("InvocationGate should block a second size check that occurs too soon", second);
    }

    /* --------------------------------------------------------------------- */
    /* 4. SUPPORTING STUBS                                                   */
    /* --------------------------------------------------------------------- */

    /**
     * Very small concrete subclass of {@link TimeBasedRollingPolicy}
     * that exposes the fields used by {@link SizeAndTimeBasedFNATP}.
     *
     * The real {@code TimeBasedRollingPolicy} contains many configuration
     * options; for the purpose of these unit tests we only need a handful
     * of them.  All other behaviour is left untouched.
     */
    private static class DummyTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        // public fields accessed directly by the FNATP implementation
        public FileNamePattern fileNamePattern;
        public FileNamePattern fileNamePatternWithoutCompSuffix;
        public CompressionMode compressionMode;

        // The base class expects a method to retrieve the "parents raw file"
        // property; we simply return null (meaning no parent raw file)
        @Override
        public String getParentsRawFileProperty() {
            return null;
        }
    }

    /**
     * Minimal concrete {@link FileNamePattern} implementation.
     *
     * The real class parses the pattern string and provides sophisticated
     * conversion.  For the unit tests we only need {@code convertMultipleArguments}
     * to return a deterministic string that contains the supplied arguments.
     */
    private static class FileNamePattern extends ch.qos.logback.core.rolling.helper.FileNamePattern {

        private final String pattern;

        public FileNamePattern(String pattern) {
            super(pattern); // call the real constructor (it exists in the library)
            this.pattern = pattern;
        }

        @Override
        public String convertMultipleArguments(Object... args) {
            // Very simple implementation: concatenate pattern with args.
            StringBuilder sb = new StringBuilder(pattern);
            sb.append("[");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) sb.append(",");
                sb.append(String.valueOf(args[i]));
            }
            sb.append("]");
            return sb.toString();
        }

        @Override
        public String toRegexForFixedDate(Instant date) {
            // Return a regex that matches the pattern – the exact content is not
            // important for the tests that use it.
            return ".*";
        }
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}

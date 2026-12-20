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
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * <p>The tests exercise:
 * <ul>
 *   <li>start() – validation of required tokens and maxFileSize handling.</li>
 *   <li>isTriggeringEvent() – both time‑based and size‑based roll‑over logic.</li>
 *   <li>checkSizeBasedTrigger() – edge cases (null file, missing maxFileSize, gate throttling).</li>
 *   <li>Getter / setter for {@code checkIncrement}.</li>
 *   <li>getCurrentPeriodsFileNameWithoutCompressionSuffix()</li>
 * </ul>
 *
 * <p>Only public constructors / methods from the supplied source are used.
 * All collaborators that belong to the Logback library are created as Mockito
 * mocks – this is allowed because they are concrete classes, not abstract
 * types or interfaces of the library.
 *
 * <p>Reflection is employed solely to set the protected {@code tbrp} field
 * (declared in {@link TimeBasedFileNamingAndTriggeringPolicyBase}) and to
 * read the protected {@code elapsedPeriodsFileName} field for verification.
 */
public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> fnatp;
    private TimeBasedRollingPolicy<Object> mockTbrp;
    private FileNamePattern mockPattern;
    private FileNamePattern mockPatternWithoutComp;
    private RollingCalendar mockCalendar;
    private ContextBase context;

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    @Before
    public void setUp() throws Exception {
        // ------------------------------------------------------------
        // 1.  Create the object under test (direct usage – the deprecated
        //     warning path is exercised in the start() tests).
        // ------------------------------------------------------------
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);

        // ------------------------------------------------------------
        // 2.  Mock collaborators required by the policy.
        // ------------------------------------------------------------
        mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        mockPattern = Mockito.mock(FileNamePattern.class);
        mockPatternWithoutComp = Mockito.mock(FileNamePattern.class);
        mockCalendar = Mockito.mock(RollingCalendar.class);

        // The policy accesses the following fields directly (package‑private)
        // on TimeBasedRollingPolicy, therefore we must inject them via
        // reflection.
        setField(mockTbrp, "fileNamePattern", mockPattern);
        setField(mockTbrp, "fileNamePatternStr", "dummy-%d-%i.log");
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockPatternWithoutComp);
        setField(mockTbrp, "compressionMode", CompressionMode.NONE);
        setField(mockTbrp, "rc", mockCalendar);
        setField(mockTbrp, "parentsRawFileProperty", null); // no raw parent file

        // -----------------------------------------------------------------
        // 3.  Wire the mocked TimeBasedRollingPolicy into the FNATP instance.
        // -----------------------------------------------------------------
        setField(fnatp, "tbrp", mockTbrp);

        // -----------------------------------------------------------------
        // 4.  Install a simple Context so that status messages are recorded.
        // -----------------------------------------------------------------
        context = new ContextBase();
        fnatp.setContext(context);
    }

    @After
    public void tearDown() {
        fnatp.stop();
    }

    // -----------------------------------------------------------------
    // Utility to set (possibly private) fields via reflection.
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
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

    // -----------------------------------------------------------------
    // Helper to read the protected field elapsedPeriodsFileName.
    // -----------------------------------------------------------------
    private String getElapsedPeriodsFileName() throws Exception {
        Field f = findField(fnatp.getClass().getSuperclass(), "elapsedPeriodsFileName");
        f.setAccessible(true);
        return (String) f.get(fnatp);
    }

    // -----------------------------------------------------------------
    // 1. start() – missing integer token => error, not started.
    // -----------------------------------------------------------------
    @Test
    public void startFailsWhenIntegerTokenMissing() throws Exception {
        // Integer token converter is null, date token converter is non‑null.
        Mockito.when(mockPattern.getIntegerTokenConverter()).thenReturn(null);
        Mockito.when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(new Object());

        // maxFileSize is mandatory – provide a dummy value so that the
        // error we are interested in is the missing integer token.
        fnatp.setMaxFileSize(new FileSize(10 * FileSize.KB_COEFFICIENT));

        fnatp.start();

        // The policy must not be marked as started.
        assertFalse("Policy should not be started when integer token is missing", fnatp.isStarted());

        // The status manager should contain an error message containing the constant.
        boolean containsError = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains(SizeAndTimeBasedFNATP.MISSING_INT_TOKEN));
        assertTrue("Error about missing integer token must be recorded", containsError);
    }

    // -----------------------------------------------------------------
    // 2. start() – missing maxFileSize => error, not started.
    // -----------------------------------------------------------------
    @Test
    public void startFailsWhenMaxFileSizeNotSet() throws Exception {
        // Both tokens are present.
        Mockito.when(mockPattern.getIntegerTokenConverter()).thenReturn(new Object());
        Mockito.when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(new Object());

        // Do NOT set maxFileSize.
        fnatp.start();

        assertFalse("Policy should not be started when maxFileSize is not set", fnatp.isStarted());

        boolean containsError = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("maxFileSize property is mandatory"));
        assertTrue("Error about missing maxFileSize must be recorded", containsError);
    }

    // -----------------------------------------------------------------
    // 3. isTriggeringEvent – time based roll‑over (currentTime >= nextCheck)
    // -----------------------------------------------------------------
    @Test
    public void isTriggeringEvent_TimeBasedRollOver() throws Exception {
        // Both tokens present and maxFileSize set.
        Mockito.when(mockPattern.getIntegerTokenConverter()).thenReturn(new Object());
        Mockito.when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(new Object());
        fnatp.setMaxFileSize(new FileSize(100)); // arbitrary non‑null size

        // Mock the conversion that builds the elapsed file name.
        Mockito.when(mockPatternWithoutComp.convertMultipleArguments(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenReturn("rolledFile.log");

        // Force the internal atomicNextCheck to a past instant.
        AtomicLong atomicNextCheck = (AtomicLong) getField(fnatp, "atomicNextCheck");
        atomicNextCheck.set(0L); // any value less than current time

        // Set a deterministic current time.
        fnatp.setCurrentTime(1_000L); // 1 second after epoch

        // Create a temporary active file (size does NOT matter for time roll‑over).
        File active = tmpFolder.newFile("active.log");
        active.deleteOnExit();

        // Trigger the policy.
        boolean result = fnatp.isTriggeringEvent(active, null);

        assertTrue("Time based roll‑over must return true", result);
        assertEquals("Elapsed file name must be the one returned by the pattern",
                "rolledFile.log", getElapsedPeriodsFileName());

        // After a time based roll‑over the counter must be reset to 0.
        int counter = (int) getField(fnatp, "currentPeriodsCounter");
        assertEquals("Current periods counter must be reset after time roll‑over", 0, counter);
    }

    // -----------------------------------------------------------------
    // 4. isTriggeringEvent – size based roll‑over (file exceeds maxFileSize)
    // -----------------------------------------------------------------
    @Test
    public void isTriggeringEvent_SizeBasedRollOver() throws Exception {
        // Tokens present.
        Mockito.when(mockPattern.getIntegerTokenConverter()).thenReturn(new Object());
        Mockito.when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(new Object());
        fnatp.setMaxFileSize(new FileSize(10)); // 10 bytes

        // Ensure the gate never throttles.
        fnatp.setCheckIncrement(Duration.buildByMilliseconds(0));

        // Mock the conversion used for the elapsed file name.
        Mockito.when(mockPatternWithoutComp.convertMultipleArguments(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenReturn("sizeRolled.log");

        // Set next check far in the future so that time based roll‑over is NOT triggered.
        AtomicLong atomicNextCheck = (AtomicLong) getField(fnatp, "atomicNextCheck");
        atomicNextCheck.set(Long.MAX_VALUE);
        fnatp.setCurrentTime(0L); // current time irrelevant for size trigger

        // Create a temporary file larger than maxFileSize.
        File bigFile = tmpFolder.newFile("big.log");
        try (java.io.FileWriter fw = new java.io.FileWriter(bigFile)) {
            for (int i = 0; i < 20; i++) {
                fw.write("xxxxxxxxxx"); // 10 bytes * 20 = 200 bytes
            }
        }
        bigFile.deleteOnExit();

        // Trigger the policy.
        boolean result = fnatp.isTriggeringEvent(bigFile, null);

        assertTrue("Size based roll‑over must return true", result);
        assertEquals("Elapsed file name must be the one returned by the pattern",
                "sizeRolled.log", getElapsedPeriodsFileName());

        // Counter must have been incremented.
        int counter = (int) getField(fnatp, "currentPeriodsCounter");
        assertEquals("Current periods counter must be incremented after size roll‑over", 1, counter);
    }

    // -----------------------------------------------------------------
    // 5. checkSizeBasedTrigger – activeFile == null
    // -----------------------------------------------------------------
    @Test
    public void checkSizeBasedTrigger_ActiveFileNull() throws Exception {
        fnatp.setMaxFileSize(new FileSize(10));
        // Directly invoke the private method via reflection.
        boolean result = (boolean) invokePrivate(fnatp, "checkSizeBasedTrigger", new Class[]{File.class, long.class},
                new Object[]{null, 0L});
        assertFalse("When activeFile is null the trigger must be false", result);
    }

    // -----------------------------------------------------------------
    // 6. checkSizeBasedTrigger – maxFileSize == null
    // -----------------------------------------------------------------
    @Test
    public void checkSizeBasedTrigger_MaxFileSizeNull() throws Exception {
        File f = tmpFolder.newFile("some.log");
        boolean result = (boolean) invokePrivate(fnatp, "checkSizeBasedTrigger", new Class[]{File.class, long.class},
                new Object[]{f, 0L});
        assertFalse("When maxFileSize is null the trigger must be false", result);
    }

    // -----------------------------------------------------------------
    // 7. checkSizeBasedTrigger – gate throttles (isTooSoon == true)
    // -----------------------------------------------------------------
    @Test
    public void checkSizeBasedTrigger_GateThrottles() throws Exception {
        fnatp.setMaxFileSize(new FileSize(10));
        // configure a gate with a large increment so that the first call is throttled
        fnatp.setCheckIncrement(Duration.buildByHours(1)); // 1 hour increment
        // make current time = 0, the gate will consider it too soon
        File f = tmpFolder.newFile("tiny.log");
        boolean result = (boolean) invokePrivate(fnatp, "checkSizeBasedTrigger", new Class[]{File.class, long.class},
                new Object[]{f, 0L});
        assertFalse("Gate throttling must prevent triggering", result);
    }

    // -----------------------------------------------------------------
    // 8. getCheckIncrement / setCheckIncrement round‑trip
    // -----------------------------------------------------------------
    @Test
    public void checkIncrementGetterSetter() {
        Duration d = Duration.buildByMinutes(15);
        fnatp.setCheckIncrement(d);
        assertEquals("Getter must return the value set via setter", d, fnatp.getCheckIncrement());
    }

    // -----------------------------------------------------------------
    // 9. getCurrentPeriodsFileNameWithoutCompressionSuffix delegates to pattern
    // -----------------------------------------------------------------
    @Test
    public void getCurrentPeriodsFileNameWithoutCompressionSuffix_DelegatesToPattern() throws Exception {
        // Prepare a pattern that returns a predictable string.
        Mockito.when(mockPatternWithoutComp.convertMultipleArguments(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenReturn("currentPeriod.log");

        // Set a known date and counter.
        setField(fnatp, "dateInCurrentPeriod", Instant.ofEpochMilli(0));
        setField(fnatp, "currentPeriodsCounter", 5);

        String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("Delegated pattern must be used", "currentPeriod.log", result);
    }

    // -----------------------------------------------------------------
    // Reflection helpers used by the tests.
    // -----------------------------------------------------------------
    private Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object[] args) throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }
}

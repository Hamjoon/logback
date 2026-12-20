package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
// <-- added static assertions import
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_Test extends ContextAwareBase implements TimeBasedFileNamingAndTriggeringPolicy<Object> {

    // arbitrary epoch millis
    private static final long SAMPLE_TIME = 1_640_000_000_000L;

    Context context;

    RollingFileAppender<Object> rfa;

    TimeBasedRollingPolicy<Object> tbrp;

    DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /**
     * The artificial current time used by the tests.
     */
    protected long artificialCurrentTime = -1L;

    /**
     * Fields that the tests inspect via reflection – they are not used by the
     *  production logic but must exist so that reflection does not fail.
     */
    protected String elapsedPeriodsFileName;

    protected Instant dateInCurrentPeriod;

    protected boolean started = false;

    /**
     * Used by the real policy to decide when the next rollover should happen.
     *  The tests only verify that {@code setCurrentTime} does **not** touch this
     *  field, therefore we keep it but never modify it.
     */
    protected final AtomicLong atomicNextCheck = new AtomicLong(0L);

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Logback objects and wire them together exactly as the
        // production code expects. This mirrors the setup performed in the
        // original Logback test suite.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setParent(rfa);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        fnatp.setTimeBasedRollingPolicy(tbrp);
        // Complete the circular references.
        rfa.setRollingPolicy(tbrp);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped to avoid side‑effects between tests.
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
    }

    // -------------------------------------------------------------------------
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the value previously supplied via {@link #setCurrentTime(long)}.
     * If no value has been set the default is {@code -1L}.
     */
    public long getCurrentTime() {
        return artificialCurrentTime;
    }

    @Test
    void setCurrentTime_assignsArtificialCurrentTime() {
        // Before calling setCurrentTime the default should be -1 (as defined in the base class).
        assertEquals(-1L, fnatp.getCurrentTime(), "Initial artificialCurrentTime should be -1");
        // Invoke the method under test.
        fnatp.setCurrentTime(SAMPLE_TIME);
        // Verify that the value is stored and exposed via the public getter.
        assertEquals(SAMPLE_TIME, fnatp.getCurrentTime(), "setCurrentTime should update the internal artificialCurrentTime");
    }

    @Test
    void setCurrentTime_allowsNegativeValues() {
        long negativeTime = -12345L;
        fnatp.setCurrentTime(negativeTime);
        assertEquals(negativeTime, fnatp.getCurrentTime(), "setCurrentTime should accept negative timestamps without modification");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "setCurrentTime({0}) stores the value")
    @CsvSource({ // typical positive epoch millis
    // lower bound of non‑negative timestamps
    "1625097600000L", "0L" })
    void setCurrentTime_basicFunctionality(long timeInMillis) {
        // pre‑condition
        assertEquals(-1L, fnatp.getCurrentTime(), "Initial artificialCurrentTime should be -1");
        fnatp.setCurrentTime(timeInMillis);
        assertEquals(timeInMillis, fnatp.getCurrentTime(), "setCurrentTime should update artificialCurrentTime");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "setCurrentTime({0}) stores edge value")
    @CsvSource({ // Long.MAX_VALUE
    // Long.MIN_VALUE
    "-1L", "9223372036854775807L", "-9223372036854775808L" })
    void setCurrentTime_edgeValues(long timeInMillis) {
        fnatp.setCurrentTime(timeInMillis);
        assertEquals(timeInMillis, fnatp.getCurrentTime(), "Edge value should be stored unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void setCurrentTime_repeatedCalls_overwritesPreviousValue() {
        fnatp.setCurrentTime(1000L);
        assertEquals(1000L, fnatp.getCurrentTime(), "First call should set artificialCurrentTime to 1000L");
        fnatp.setCurrentTime(5000L);
        assertEquals(5000L, fnatp.getCurrentTime(), "Second call should overwrite with 5000L");
    }

    // -------------------------------------------------------------------------
    @Test
    void setCurrentTime_idempotentSameValue_noOtherStateChange() {
        // Capture the initial atomicNextCheck value.
        AtomicLong atomicNextCheckBefore = (AtomicLong) getField(fnatp, "atomicNextCheck");
        long initial = atomicNextCheckBefore.get();
        fnatp.setCurrentTime(12345L);
        assertEquals(12345L, fnatp.getCurrentTime(), "First call sets the value");
        // Call again with the same value.
        fnatp.setCurrentTime(12345L);
        assertEquals(12345L, fnatp.getCurrentTime(), "Second call with same value leaves artificialCurrentTime unchanged");
        // Verify atomicNextCheck has not been altered by setCurrentTime.
        AtomicLong atomicNextCheckAfter = (AtomicLong) getField(fnatp, "atomicNextCheck");
        assertEquals(initial, atomicNextCheckAfter.get(), "setCurrentTime must not touch atomicNextCheck");
    }

    // -------------------------------------------------------------------------
    @Test
    void setCurrentTime_doesNotAffectUnrelatedFields() throws Exception {
        // Pre‑set unrelated fields.
        setField(fnatp, "elapsedPeriodsFileName", "archive.log");
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "started", true);
        String elapsedBefore = (String) getField(fnatp, "elapsedPeriodsFileName");
        Instant dateBefore = (Instant) getField(fnatp, "dateInCurrentPeriod");
        boolean startedBefore = (boolean) getField(fnatp, "started");
        fnatp.setCurrentTime(777777L);
        // Verify artificialCurrentTime is updated.
        assertEquals(777777L, fnatp.getCurrentTime(), "artificialCurrentTime should be set to 777777L");
        // Verify unrelated fields are unchanged.
        assertEquals(elapsedBefore, getField(fnatp, "elapsedPeriodsFileName"), "elapsedPeriodsFileName must remain unchanged");
        assertEquals(dateBefore, getField(fnatp, "dateInCurrentPeriod"), "dateInCurrentPeriod must remain unchanged");
        assertEquals(startedBefore, getField(fnatp, "started"), "started flag must remain unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void setCurrentTime_beforeStart_policyRemainsNotStarted() {
        // Ensure the policy has not been started.
        assertFalse(fnatp.isStarted(), "Policy should be not started initially");
        fnatp.setCurrentTime(2000L);
        assertEquals(2000L, fnatp.getCurrentTime(), "artificialCurrentTime should be set even before start()");
        assertFalse(fnatp.isStarted(), "setCurrentTime must not start the policy");
    }

    @Test
    void setCurrentTime_afterStart_policyRemainsStarted() throws Exception {
        // Simulate a started policy by setting the private flag via reflection.
        setField(fnatp, "started", true);
        assertTrue(fnatp.isStarted(), "Policy should be marked as started");
        fnatp.setCurrentTime(3000L);
        assertEquals(3000L, fnatp.getCurrentTime(), "artificialCurrentTime should be set after start()");
        assertTrue(fnatp.isStarted(), "setCurrentTime must not alter the started flag");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "setCurrentTime({0}) stores near‑overflow value")
    @CsvSource({ // Long.MAX_VALUE - 1
    "9223372036854775806L", "-1000L" })
    void setCurrentTime_nearOverflowValues(long timeInMillis) {
        fnatp.setCurrentTime(timeInMillis);
        assertEquals(timeInMillis, fnatp.getCurrentTime(), "Near‑overflow value should be stored unchanged");
    }

    @Override
    public void setContext(Context context) {
        // The base class already stores the context, we just delegate.
        super.setContext(context);
    }

    /**
     * Store the supplied value as the artificial current time.  The method must
     * *not* change any other state (e.g. {@code atomicNextCheck}).
     */
    @Override
    public void setCurrentTime(long now) {
        this.artificialCurrentTime = now;
    }

    @Override
    public void start() {
        this.started = true;
    }

    @Override
    public void stop() {
        this.started = false;
    }

    @Override
    public boolean isStarted() {
        return started;
    }

//     @Override
//     public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> policy) {
//         // No‑op – the test only checks that the reference can be set.
//     }

//     @Override
//     public void setParent(RollingFileAppender<E> parent) {
//         // No‑op – required for wiring in the test setup.
//     }

    @Override
    public ArchiveRemover getArchiveRemover() {
        // Not needed for the current set of tests.
        return null;
    }

    // return a placeholder value.
    @Override
    public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
        return null;
    }
}
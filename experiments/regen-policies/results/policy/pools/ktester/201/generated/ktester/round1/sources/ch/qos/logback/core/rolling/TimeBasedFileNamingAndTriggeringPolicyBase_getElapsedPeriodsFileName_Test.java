import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
// import ch.qos.logback.core.rolling.helper.RollingFileAppender;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_Test {

    // -------------------------------------------------------------------------
    private static final long MILLIS_IN_MINUTE = 60 * 1000L;

    private Context context;

//     private RollingFileAppender<Object> rfa;

//     private TimeBasedRollingPolicy<Object> tbrp;

//     private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

//     class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

//         @Override
//         public void start() {
//             try {
//                 Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
//                 f.setAccessible(true);
//                 f.set(this, "log-2023-01-01.zip");
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//             super.start();
//         }
    }

    /**
     * Helper subclass used in the first test case – it sets the
     * {@code elapsedPeriodsFileName} field during {@code start()} to mimic the
     * behaviour of the real policy.
     */
//     class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        @Override
        public void start() {
            try {
                Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
                f.setAccessible(true);
                f.set(this, "log-2023-01-01.zip");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            super.start();
        }
    }

//     class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        @Override
        public void start() {
            try {
                Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
                f.setAccessible(true);
                f.set(this, "log-2023-01-01.zip");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            super.start();
        }
    }

    // ensure proper start lifecycle
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Logback context and the objects needed for the policy.
        context = new ContextBase();
//         rfa = new RollingFileAppender<>();
        rfa.setContext(context);
//         tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
//         fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the objects together exactly as Logback would do in production.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the components to avoid side‑effects between tests.
        if (fnatp != null && fnatp.isStarted()) {
            fnatp.stop();
        }
        if (tbrp != null && tbrp.isStarted()) {
            tbrp.stop();
        }
        if (rfa != null && rfa.isStarted()) {
            rfa.stop();
        }
    }

    /**
     * Uses reflection to set the protected {@code elapsedPeriodsFileName} field
     * on the supplied policy instance.
     */
//     private void setElapsedPeriodsFileNameViaReflection(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy, String value) throws Exception {
//         Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
//         f.setAccessible(true);
//         f.set(policy, value);
//     }

    /**
     * Verify that {@code getElapsedPeriodsFileName()} returns {@code null}
     * before the policy has been started.
     */
    @Test
    void getElapsedPeriodsFileName_beforeStart_returnsNull() {
        // No start() call – the policy is in its initial state.
        assertNull(fnatp.getElapsedPeriodsFileName(), "Elapsed periods file name should be null before the policy is started.");
    }

    /**
     * Verify that after a successful triggering event the elapsed periods file
     * name reflects the file name pattern for the *previous* period.
     *
     * The test mirrors the behaviour exercised in the original Logback test
     * suite (see {@code TimeBasedFileNamingAndTriggeringPolicyBaseTest.singleDate}).
     */
    @Test
    void getElapsedPeriodsFileName_afterTrigger_returnsExpectedValue() {
        // Tuesday December 20th 17:59:01 CET 2011 (epoch millis)
        long startTime = 1324400341553L;
        // Configure a simple pattern that contains a single date token.
        tbrp.setFileNamePattern("foo-%d{yyyy-MM'T'mm}.log");
        // Initialise the rolling policy and the naming policy.
        tbrp.start();
        // set artificial clock
        fnatp.setCurrentTime(startTime);
        fnatp.start();
        // Move the clock forward by one minute – this should cause a period
        // transition and therefore a triggering event.
        fnatp.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        // The policy should now report a triggering event.
        assertTrue(fnatp.isTriggeringEvent((File) null, null), "A period transition should trigger a rollover.");
        // The method under test – it must now contain the file name of the
        // *elapsed* period (the period that just finished).
        String elapsed = fnatp.getElapsedPeriodsFileName();
        // Expected value based on the pattern and the timestamps above.
        assertEquals("foo-2011-12T59.log", elapsed, "Elapsed periods file name does not match the expected value.");
    }

    /**
     * Group: GetElapsedPeriodsFileName_Default
     *
     * When a newly instantiated policy has never been started or modified,
     * {@code getElapsedPeriodsFileName()} must return {@code null}.
     */
    @Test
    void GetElapsedPeriodsFileName_Default_returnsNull() {
        assertNull(fnatp.getElapsedPeriodsFileName(), "Newly instantiated policy should have null elapsedPeriodsFileName.");
    }

    /**
     * Group: GetElapsedPeriodsFileName_AfterManualSet
     *
     * Directly set the protected field via reflection and verify the getter
     * returns the exact value.
     */
    @Test
    void GetElapsedPeriodsFileName_AfterManualSet_returnsSetValue() throws Exception {
        String expected = "archive-2023.log";
        setElapsedPeriodsFileNameViaReflection(fnatp, expected);
        assertEquals(expected, fnatp.getElapsedPeriodsFileName(), "Getter should return the manually set value.");
    }

    /**
     * Group: GetElapsedPeriodsFileName_EmptyString
     *
     * Setting the field to an empty string must be reflected unchanged by the getter.
     */
    @Test
    void GetElapsedPeriodsFileName_EmptyString_returnsEmptyString() throws Exception {
        setElapsedPeriodsFileNameViaReflection(fnatp, "");
        assertEquals("", fnatp.getElapsedPeriodsFileName(), "Getter should return an empty string when that is the stored value.");
    }

    /**
     * Group: GetElapsedPeriodsFileName_LongString
     *
     * Verify that very long filenames are returned unchanged.
     */
    @Test
    void GetElapsedPeriodsFileName_LongString_returnsFullString() throws Exception {
        String longName = "a".repeat(200) + ".log";
        setElapsedPeriodsFileNameViaReflection(fnatp, longName);
        assertEquals(longName, fnatp.getElapsedPeriodsFileName(), "Getter should return the full long filename without truncation.");
    }

    /**
     * Group: GetElapsedPeriodsFileName_AfterStartSetsValue
     *
     * A concrete subclass overrides {@code start()} to assign a value to
     * {@code elapsedPeriodsFileName}. After {@code start()} the getter must
     * return that value.
     */
//     @Test
//     void GetElapsedPeriodsFileName_AfterStartSetsValue_returnsValueFromStart() {
//         // Create a tiny subclass that sets the field during start().
//         class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
// 
//             @Override
//             public void start() {
//                 try {
//                     Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
//                     f.setAccessible(true);
//                     f.set(this, "log-2023-01-01.zip");
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//                 super.start();
//             }
//         }
//         TestPolicy testPolicy = new TestPolicy();
//         testPolicy.setContext(context);
//         testPolicy.setTimeBasedRollingPolicy(tbrp);
//         testPolicy.start();
//         assertEquals("log-2023-01-01.zip", testPolicy.getElapsedPeriodsFileName(), "Getter should return the value set inside overridden start().");
//         testPolicy.stop();
//     }

    /**
     * Group: GetElapsedPeriodsFileName_ConcurrencyVisibility
     *
     * Demonstrates that a value written by one thread becomes visible to another
     * thread that repeatedly reads the getter.
     */
    @Test
    void GetElapsedPeriodsFileName_ConcurrencyVisibility_eventualVisibility() throws Exception {
        final String expected = "concurrent-value";
        final int readerIterations = 10_000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        final AtomicReference<String> observed = new AtomicReference<>(null);
        // Writer task – sets the field after a short pause.
        Callable<Void> writer = () -> {
            // wait for the reader to be ready
            startLatch.await();
            // tiny delay to increase interleaving chance
            Thread.sleep(10);
            setElapsedPeriodsFileNameViaReflection(fnatp, expected);
            return null;
        };
        // Reader task – repeatedly calls the getter until it sees the expected value
        // or exhausts the iteration budget.
        Callable<Void> reader = () -> {
            // signal writer that reading has started
            startLatch.countDown();
            for (int i = 0; i < readerIterations; i++) {
                String val = fnatp.getElapsedPeriodsFileName();
                if (expected.equals(val)) {
                    observed.set(val);
                    break;
                }
                Thread.yield();
            }
            return null;
        };
        Future<Void> writerFuture = executor.submit(writer);
        Future<Void> readerFuture = executor.submit(reader);
        writerFuture.get(5, TimeUnit.SECONDS);
        readerFuture.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertEquals(expected, observed.get(), "Reader thread should eventually observe the value written by the writer thread.");
    }
}
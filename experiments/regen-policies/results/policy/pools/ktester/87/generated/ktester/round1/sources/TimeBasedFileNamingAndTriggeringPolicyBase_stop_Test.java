package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_stop_Test {

    // Shared objects used by all tests
    private static Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /**
     * A concrete subclass that exposes protected functionality of
     * {@link DefaultTimeBasedFileNamingAndTriggeringPolicy} for testing.
     */
    static class ExposedPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        /* --------------------------------------------------------------------- *
         *  Delegating methods that expose protected members of the base class   *
         * --------------------------------------------------------------------- */
        public void exposeWithErrors() {
            // The base class does not provide a public API to force an error state.
            // We achieve this via reflection by setting the internal errorFree flag to false.
            try {
                Field f = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("errorFree");
                f.setAccessible(true);
                f.set(this, false);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public void exposeSetDateInCurrentPeriod(long ts) {
            setDateInCurrentPeriod(ts);
        }

        public Instant exposeGetDateInCurrentPeriod() {
            return (Instant) getField(this, "dateInCurrentPeriod");
        }

        public void exposeSetCurrentTime(long t) {
            setCurrentTime(t);
        }

        public long exposeGetCurrentTime() {
            return getCurrentTime();
        }

        public String exposeGetElapsedPeriodsFileName() {
            return getElapsedPeriodsFileName();
        }

        public ArchiveRemover exposeGetArchiveRemover() {
            return getArchiveRemover();
        }

        public boolean exposeIsErrorFree() {
            // The base class defines a protected method isErrorFree()
            return isErrorFree();
        }

        /* --------------------------------------------------------------------- *
         *  Helper for reflective field access (used by exposeGetDateInCurrentPeriod) *
         * --------------------------------------------------------------------- */
        private static Object getField(Object target, String name) {
            Class<?> c = target.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            throw new IllegalArgumentException("Field '" + name + "' not found");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context once for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for every test to avoid cross‑test contamination
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        fnatp = new ExposedPolicy();
        // Configure the rolling policy with a minimal, valid file name pattern.
        // This prevents NPEs when the policy is started during the tests.
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // Wire the objects together exactly as the production code expects
        rfa.setContext(context);
        tbrp.setContext(context);
        fnatp.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the policy to release any resources it may have acquired.
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        rfa.stop();
    }

    // --------------------------------------------------------------------- //
    private static void setField(Object target, String name, Object value) {
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Exception e) {
                fail("Unable to set field '" + name + "': " + e);
                return;
            }
        }
        fail("Field '" + name + "' not found on target " + target);
    }

    private static Object getField(Object target, String name) {
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Exception e) {
                fail("Unable to get field '" + name + "': " + e);
                return null;
            }
        }
        fail("Field '" + name + "' not found on target " + target);
        return null;
    }

    @Test
    void stopShouldMarkPolicyAsNotStarted() {
        tbrp.start();
        fnatp.start();
        assertTrue(fnatp.isStarted(), "Policy should be started before calling stop()");
        fnatp.stop();
        assertFalse(fnatp.isStarted(), "Policy should report not started after stop()");
    }

    @Test
    void stopWhenAlreadyStoppedIsIdempotent() {
        assertFalse(fnatp.isStarted(), "Policy should initially be not started");
        fnatp.stop();
        assertFalse(fnatp.isStarted(), "Policy should remain not started after stop() called on a stopped instance");
    }

    @Test
    @DisplayName("atomicNextCheck retains its value after stop()")
    void atomicNextCheckUnchangedAfterStop() {
        fnatp.start();
        AtomicLong atomic = (AtomicLong) getField(fnatp, "atomicNextCheck");
        atomic.set(12345L);
        long before = atomic.get();
        fnatp.stop();
        long after = atomic.get();
        assertEquals(12345L, before, "Pre‑condition: atomicNextCheck must be 12345");
        assertEquals(12345L, after, "atomicNextCheck must stay unchanged after stop()");
    }

    @Test
    @DisplayName("artificialCurrentTime retains its value after stop()")
    void artificialCurrentTimeUnchangedAfterStop() {
        long artificial = 1_610_000_000_000L;
        setField(fnatp, "artificialCurrentTime", artificial);
        fnatp.start();
        long before = (long) getField(fnatp, "artificialCurrentTime");
        fnatp.stop();
        long after = (long) getField(fnatp, "artificialCurrentTime");
        assertEquals(artificial, before, "Pre‑condition: artificialCurrentTime must be set");
        assertEquals(artificial, after, "artificialCurrentTime must stay unchanged after stop");
    }

    @Test
    @DisplayName("stop() does not throw NPE when optional internal fields are null")
    void stopHandlesNullInternalFieldsGracefully() {
        setField(fnatp, "archiveRemover", null);
        setField(fnatp, "rc", null);
        setField(fnatp, "elapsedPeriodsFileName", null);
        fnatp.start();
        assertTrue(fnatp.isStarted(), "Policy must be started before stop");
        assertDoesNotThrow(() -> fnatp.stop(), "stop() must not throw even when internal fields are null");
        assertFalse(fnatp.isStarted(), "Policy must be not started after stop");
    }
}

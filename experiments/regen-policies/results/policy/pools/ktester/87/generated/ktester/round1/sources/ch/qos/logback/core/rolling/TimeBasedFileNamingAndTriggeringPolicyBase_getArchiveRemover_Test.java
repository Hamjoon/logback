package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_Test {

    private static final String SIMPLE_PATTERN = "log-%d{yyyy-MM-dd}.log";

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /* --------------------------------------------------------------------- */
    private static class MinimalPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

        @Override
        protected long computeNextCheck(long timestamp) {
            return 0L;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public long getCurrentTime() {
            return System.currentTimeMillis();
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        protected boolean isErrorFree() {
            return true;
        }

        @Override
        public boolean isStarted() {
            return super.started;
        }

        @Override
        public void start() {
            // Intentionally do NOT initialise archiveRemover.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        // -----------------------------------------------------------------
        // The abstract method from TriggeringPolicy that must be implemented.
        @Override
        public boolean isTriggeringEvent(File file, E event) {
            // Minimal implementation – never triggers.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and the required rolling infrastructure.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern(SIMPLE_PATTERN);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the components together exactly as the production code expects.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the policy if it was started to avoid side‑effects on other tests.
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
    }

    @Test
    void archiveRemoverIsNullBeforePolicyStart() {
        // At this point the rolling policy has not been started,
        // therefore the ArchiveRemover should still be null.
        ArchiveRemover remover = fnatp.getArchiveRemover();
        assertNull(remover, "ArchiveRemover should be null before the policy is started");
    }

    @Test
    void archiveRemoverIsCreatedAfterPolicyStart() {
        // Starting the TimeBasedRollingPolicy triggers the creation of the ArchiveRemover.
        tbrp.start();
        // The FNATP does not need an explicit start – it is started indirectly
        // by the TimeBasedRollingPolicy. Nevertheless, we call start() to be safe.
        fnatp.start();
        ArchiveRemover remover = fnatp.getArchiveRemover();
        assertNotNull(remover, "ArchiveRemover should be instantiated after the policy is started");
        assertTrue(remover instanceof ArchiveRemover, "Returned object should be an instance of ArchiveRemover");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultBehavior_archiveRemoverIsNullBeforeStart() {
        ArchiveRemover remover = fnatp.getArchiveRemover();
        assertNull(remover, "When a new TimeBasedFileNamingAndTriggeringPolicyBase instance is created, the archiveRemover field must be null.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void afterSettingArchiveRemoverViaReflection_returnsInjectedMock(@Mock ArchiveRemover mockRemover) throws Exception {
        // Inject the mock into the private field.
        Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        field.setAccessible(true);
        field.set(fnatp, mockRemover);
        // Getter must return exactly the same instance.
        ArchiveRemover returned = fnatp.getArchiveRemover();
        assertSame(mockRemover, returned, "getArchiveRemover() should return the mock that was injected via reflection.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void afterStart_initialisesArchiveRemover() {
        // Starting the rolling policy triggers creation of ArchiveRemover inside FNATP.
        // this will also start the FNATP
        tbrp.start();
        // The FNATP may have been started indirectly; call start() explicitly for safety.
        fnatp.start();
        ArchiveRemover remover = fnatp.getArchiveRemover();
        assertNotNull(remover, "After start() the policy should have instantiated an ArchiveRemover.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void idempotentGetter_returnsSameInstance(@Mock ArchiveRemover mockRemover) throws Exception {
        // Inject mock.
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        f.set(fnatp, mockRemover);
        ArchiveRemover first = fnatp.getArchiveRemover();
        ArchiveRemover second = fnatp.getArchiveRemover();
        assertSame(first, second, "Multiple invocations of getArchiveRemover() must return the identical object reference.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearedAfterStop_returnsNull() {
        // Ensure the remover is created.
        tbrp.start();
        fnatp.start();
        assertNotNull(fnatp.getArchiveRemover(), "Pre‑condition: ArchiveRemover must be non‑null after start.");
        // Stop the policy – the default implementation clears the remover.
        fnatp.stop();
        assertNull(fnatp.getArchiveRemover(), "After stop() the ArchiveRemover should be cleared (null).");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void noArchiveRemoverAfterStartWhenSubclassDoesNotCreateIt() {
        MinimalPolicy<Object> minimal = new MinimalPolicy<>();
        minimal.setContext(context);
        // start does nothing special
        minimal.start();
        assertNull(minimal.getArchiveRemover(), "A subclass that never creates an ArchiveRemover must still return null from the getter after start().");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void resetToNullViaReflectionAfterBeingSet(@Mock ArchiveRemover mockRemover) throws Exception {
        // Inject mock first.
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        f.set(fnatp, mockRemover);
        assertSame(mockRemover, fnatp.getArchiveRemover(), "Sanity check – getter must return the injected mock.");
        // Now reset the field to null.
        f.set(fnatp, null);
        assertNull(fnatp.getArchiveRemover(), "After resetting the private field to null via reflection, getter must return null.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void concurrentVisibilityOfArchiveRemover(@Mock ArchiveRemover mockRemover) throws Exception {
        // Use a CountDownLatch to make sure the writer thread runs first.
        CountDownLatch writerDone = new CountDownLatch(1);
        AtomicReference<ArchiveRemover> observed = new AtomicReference<>();
        // Writer thread – injects the mock.
        Thread writer = new Thread(() -> {
            try {
                Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
                f.setAccessible(true);
                f.set(fnatp, mockRemover);
            } catch (Exception e) {
                fail("Reflection failed in writer thread: " + e);
            } finally {
                writerDone.countDown();
            }
        });
        // Reader thread – polls until a non‑null value is observed.
        Thread reader = new Thread(() -> {
            // Wait for writer to have performed the injection.
            try {
                writerDone.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // Repeatedly read the getter.
            for (int i = 0; i < 100; i++) {
                ArchiveRemover r = fnatp.getArchiveRemover();
                if (r != null) {
                    observed.set(r);
                    break;
                }
                // tiny pause to avoid a tight loop.
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        writer.start();
        reader.start();
        writer.join(2000);
        reader.join(2000);
        assertNotNull(observed.get(), "Reader thread should eventually see a non‑null ArchiveRemover after writer injects it.");
        assertSame(mockRemover, observed.get(), "The instance observed by the reader must be exactly the mock injected by the writer.");
    }
}

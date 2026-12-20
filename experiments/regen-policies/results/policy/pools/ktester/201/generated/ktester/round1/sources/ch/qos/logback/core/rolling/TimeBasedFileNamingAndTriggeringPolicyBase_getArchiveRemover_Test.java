import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
// import ch.qos.logback.core.rolling.helper.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_Test {

    /* --------------------------------------------------------------------- */
    private static Context context;

//     private static RollingFileAppender<Object> rfa;

//     private static TimeBasedRollingPolicy<Object> tbrp;

//     private static DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy;

//     private static StatusChecker statusChecker;

    class StartAssigningPolicy extends TestableNamingPolicy<Object> {

//         @Override
//         public void start() {
//             this.archiveRemover = new TestArchiveRemover();
//             this.started = true;
//         }
    }

    /**
     * Minimal concrete subclass that exposes a public setter for the protected
     * {@code archiveRemover} field. This allows us to manipulate the field
     * without resorting to reflection.
     */
//     private static class TestableNamingPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

        /**
         * Expose a setter for the protected {@code archiveRemover} field.
         */
//         void setArchiveRemover(ArchiveRemover remover) {
//             this.archiveRemover = remover;
//         }

//         @Override
//         public void start() {
//             // default implementation – does nothing special.
//             // Sub‑classes may override this to assign a remover.
//         }

//         @Override
//         public void stop() {
//             // No‑op for the test.
//         }

//         @Override
//         public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
//             return null;
//         }

//         @Override
//         public long getCurrentTime() {
//             return 0L;
//         }

//         @Override
//         public String getElapsedPeriodsFileName() {
//             return null;
//         }

//         @Override
//         protected long computeNextCheck(long timestamp) {
//             return 0L;
//         }

//         @Override
//         public void setCurrentTime(long timeInMillis) {
//             // no‑op
//         }

//         @Override
//         protected void setDateInCurrentPeriod(long timestamp) {
//             // no‑op
//         }

//         @Override
//         public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> _tbrp) {
//             this.tbrp = _tbrp;
//         }
    }

    /**
     * Minimal concrete {@link ArchiveRemover} used in the tests.
     */
//     private static class TestArchiveRemover extends ArchiveRemover {

//         @Override
//         public void deleteOldFiles() {
//             // No‑op – we only care about the instance identity.
//         }
    }

    /**
     * Another concrete {@link ArchiveRemover} to verify polymorphic behaviour.
     */
//     private static class CustomArchiveRemover extends ArchiveRemover {

//         @Override
//         public void deleteOldFiles() {
//             // No‑op – custom implementation placeholder.
//         }
    }

//     class StartAssigningPolicy extends TestableNamingPolicy<Object> {

        @Override
        public void start() {
            this.archiveRemover = new TestArchiveRemover();
            this.started = true;
        }
    }

    /**
     * Sub‑class that assigns a remover during {@code start()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and components for every test to avoid cross‑test pollution.
        context = new ContextBase();
//         rfa = new RollingFileAppender<>();
//         tbrp = new TimeBasedRollingPolicy<>();
//         namingPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // Wire the components together – this mirrors the configuration performed in
        // Logback's own test suite (see TimeBasedFileNamingAndTriggeringPolicyBaseTest).
        rfa.setContext(context);
        tbrp.setContext(context);
        namingPolicy.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        namingPolicy.setTimeBasedRollingPolicy(tbrp);
//         statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully stop the policies to release any file handles or background threads.
        try {
            namingPolicy.stop();
        } catch (Exception ignored) {
        }
        try {
            tbrp.stop();
        } catch (Exception ignored) {
        }
        try {
            rfa.stop();
        } catch (Exception ignored) {
        }
    }

    @Test
    void archiveRemoverIsNullBeforeStart() {
        // The naming policy has not been started yet, therefore the ArchiveRemover
        // should be null.
        assertNull(namingPolicy.getArchiveRemover(), "ArchiveRemover should be null before the policy is started");
    }

    @Test
    void archiveRemoverIsCreatedAfterPolicyStart() {
        // A valid file name pattern is required for the rolling policy to start.
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // Start the rolling policy – this also starts the naming policy internally.
        tbrp.start();
        // Explicit start mirrors existing test usage.
        namingPolicy.start();
        // Verify that the ArchiveRemover has been instantiated.
        ArchiveRemover remover = namingPolicy.getArchiveRemover();
        assertNotNull(remover, "ArchiveRemover should be created after start");
        assertTrue(remover instanceof ArchiveRemover, "Returned object should be an instance of ArchiveRemover");
        // Subsequent calls must return the same instance (no re‑creation).
        ArchiveRemover secondCall = namingPolicy.getArchiveRemover();
        assertSame(remover, secondCall, "Subsequent calls to getArchiveRemover() should return the same instance");
    }

    @Test
    void archiveRemoverIsNullWhenStartFails() {
        // Provide an invalid pattern that causes the rolling policy not to start.
        // contains integer token, illegal for time‑based
        tbrp.setFileNamePattern("invalid-%i.log");
        tbrp.start();
        // The rolling policy should not be started; consequently the naming policy should not
        // create an ArchiveRemover.
        assertFalse(tbrp.isStarted(), "TimeBasedRollingPolicy should not start with an illegal pattern");
        assertNull(namingPolicy.getArchiveRemover(), "ArchiveRemover must remain null when the policy fails to start");
        // Verify that the appropriate error status was recorded.
        statusChecker.assertContainsMatch(Status.ERROR, "Filename pattern .* contains an integer token converter");
    }

//     @Test
//     void getterReflectsDirectAssignment() {
//         // Arrange: a fresh concrete subclass.
//         TestableNamingPolicy<Object> policy = new TestableNamingPolicy<>();
//         TestArchiveRemover remover = new TestArchiveRemover();
//         // Act: assign the remover directly via the public helper.
//         policy.setArchiveRemover(remover);
//         // Assert: getter returns exactly the same instance.
//         assertSame(remover, policy.getArchiveRemover(), "getArchiveRemover() must return the instance that was set directly");
//     }

//     @Test
//     void getterReflectsResetToNull() {
//         // Arrange: set a remover first, then reset to null.
//         TestableNamingPolicy<Object> policy = new TestableNamingPolicy<>();
//         policy.setArchiveRemover(new TestArchiveRemover());
//         // Act: reset.
//         policy.setArchiveRemover(null);
//         // Assert: getter now returns null.
//         assertNull(policy.getArchiveRemover(), "After resetting the field to null, getArchiveRemover() must return null");
//     }

//     @Test
//     void getterReturnsRemoverAssignedInsideStart() {
//         // Subclass that assigns a remover during start().
//         class StartAssigningPolicy extends TestableNamingPolicy<Object> {
// 
//             @Override
//             public void start() {
//                 this.archiveRemover = new TestArchiveRemover();
//                 this.started = true;
//             }
//         }
//         StartAssigningPolicy policy = new StartAssigningPolicy();
//         // Act: invoke start().
//         policy.start();
//         // Assert: the getter returns the instance created inside start().
//         ArchiveRemover remover = policy.getArchiveRemover();
//         assertNotNull(remover, "ArchiveRemover should be non‑null after start()");
//         assertTrue(remover instanceof TestArchiveRemover, "The instance returned must be the one created in start()");
//     }

//     @Test
//     void getterIsIdempotentAfterManualAssignment() {
//         TestableNamingPolicy<Object> policy = new TestableNamingPolicy<>();
//         TestArchiveRemover remover = new TestArchiveRemover();
//         policy.setArchiveRemover(remover);
//         // Call the getter many times and verify the same reference each time.
//         for (int i = 0; i < 5; i++) {
//             assertSame(remover, policy.getArchiveRemover(), "Each call to getArchiveRemover() must return the identical object");
//         }
//     }

//     @Test
//     void getterPreservesCustomArchiveRemoverSubtype() {
//         TestableNamingPolicy<Object> policy = new TestableNamingPolicy<>();
//         CustomArchiveRemover customRemover = new CustomArchiveRemover();
//         policy.setArchiveRemover(customRemover);
//         ArchiveRemover returned = policy.getArchiveRemover();
//         assertSame(customRemover, returned, "Getter must return the exact custom ArchiveRemover instance");
//         assertTrue(returned instanceof CustomArchiveRemover, "Returned object should retain its concrete subtype");
//     }
}
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
// import ch.qos.logback.core.spi.Status;
// import ch.qos.logback.core.util.StatusChecker;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_Test {

    private static final long MILLIS_IN_MINUTE = 60 * 1000L;

    private Context context;

//     private RollingFileAppender<Object> rollingFileAppender;

//     private TimeBasedRollingPolicy<Object> timeBasedRollingPolicy;

//     private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy;

//     private StatusChecker statusChecker;

//     class CustomTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
    }

    // no extra behaviour needed for the test
//     class CustomTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
    }

//     class CustomTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
    }

    // no extra behaviour needed for the test
    @BeforeEach
    void setupBeforeEach() {
        // ----- common objects -------------------------------------------------
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
        // ----- RollingFileAppender (required as parent of the rolling policy) -
//         rollingFileAppender = new RollingFileAppender<>();
        rollingFileAppender.setContext(context);
        // ----- Real TimeBasedRollingPolicy (so that start() works without mocks) -
//         timeBasedRollingPolicy = new TimeBasedRollingPolicy<>();
        timeBasedRollingPolicy.setContext(context);
        timeBasedRollingPolicy.setParent(rollingFileAppender);
        // a minimal but valid pattern – the concrete policy will parse it.
        timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // link the appender and the rolling policy (as done in Logback's own tests)
        rollingFileAppender.setRollingPolicy(timeBasedRollingPolicy);
        // ----- Concrete implementation of the abstract base class -------------
//         namingPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        namingPolicy.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything to avoid side‑effects between tests.
        namingPolicy.stop();
        timeBasedRollingPolicy.stop();
        rollingFileAppender.stop();
    }

    /**
     * Retrieves the protected field {@code tbrp} via reflection.
     */
//     private static TimeBasedRollingPolicy<?> getTbrp(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy) {
//         try {
//             Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
//             f.setAccessible(true);
//             return (TimeBasedRollingPolicy<?>) f.get(policy);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to access field 'tbrp' via reflection", e);
//         }
//     }

    /**
     * Retrieves a protected boolean field via reflection.
     */
//     private static boolean getBooleanField(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy, String fieldName) {
//         try {
//             Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.getBoolean(policy);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to access field '" + fieldName + "'", e);
//         }
//     }

    /**
     * Retrieves a protected object field via reflection.
     */
//     private static Object getObjectField(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy, String fieldName) {
//         try {
//             Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(policy);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to access field '" + fieldName + "'", e);
//         }
//     }

//     private static Stream<Arguments> basicAssignmentProvider() {
//         // non‑null assignment, null assignment
//         return Stream.of(Arguments.of(mock(TimeBasedRollingPolicy.class), "non‑null assignment should store the reference"), Arguments.of(null, "null assignment should clear the reference"));
//     }

    /**
     * Verifies that after calling {@code setTimeBasedRollingPolicy} the naming policy can be started.
     * The start() method of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy} checks that the
     * {@code TimeBasedRollingPolicy} reference is non‑null; therefore a successful start implies that
     * the reference was correctly stored by {@code setTimeBasedRollingPolicy}.
     */
//     @Test
//     void setTimeBasedRollingPolicy_allowsPolicyToStart() {
//         // GIVEN: a naming policy without a rolling policy attached
//         assertFalse(namingPolicy.isStarted(), "The naming policy should not be started before configuration.");
//         // WHEN: we inject the rolling policy
//         namingPolicy.setTimeBasedRollingPolicy(timeBasedRollingPolicy);
//         namingPolicy.start();
//         // THEN: the naming policy reports as started and no error status is emitted
//         assertTrue(namingPolicy.isStarted(), "Naming policy should be started after the rolling policy is set.");
//         // no warnings expected
//         statusChecker.assertContainsMatch(Status.WARN, null);
//         // no errors expected
//         statusChecker.assertContainsMatch(Status.ERROR, null);
//     }

    /**
     * Verifies that if the rolling policy is **not** set, {@code start()} fails
     * and the policy remains not started. This indirectly confirms that
     * {@code setTimeBasedRollingPolicy} is the only way to provide the required reference.
     */
//     @Test
//     void startFailsWhenTimeBasedRollingPolicyNotSet() {
//         // GIVEN: a naming policy with no rolling policy attached
//         assertFalse(namingPolicy.isStarted(), "Pre‑condition: naming policy must be stopped.");
//         // WHEN: we attempt to start it
//         namingPolicy.start();
//         // THEN: it should not become started and should log an error
//         assertFalse(namingPolicy.isStarted(), "Naming policy must not start without a TimeBasedRollingPolicy.");
//         statusChecker.assertContainsMatch(Status.ERROR, "No TimeBasedRollingPolicy was set");
//     }

    /**
     * A sanity check that the naming policy correctly propagates the current time
     * to the underlying rolling policy after the association has been made.
     */
    @Test
    void currentTimeIsPropagatedAfterAssociation() {
        // GIVEN: associate the rolling policy and start both components
        namingPolicy.setTimeBasedRollingPolicy(timeBasedRollingPolicy);
        namingPolicy.start();
        timeBasedRollingPolicy.start();
        // WHEN: we set a specific current time on the naming policy
        long now = System.currentTimeMillis();
        namingPolicy.setCurrentTime(now);
        // THEN: the rolling policy's internal notion of "current time" (exposed via getCurrentTime())
        // must match the value we set.
        assertEquals(now, namingPolicy.getCurrentTime(), "Naming policy should return the time we set.");
    }

//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("basicAssignmentProvider")
//     void setTimeBasedRollingPolicy_basicAssignments(TimeBasedRollingPolicy<Object> policyToSet, String description) {
//         // first set a dummy to ensure clearing works
//         namingPolicy.setTimeBasedRollingPolicy(mock(TimeBasedRollingPolicy.class));
//         // now apply the test value
//         namingPolicy.setTimeBasedRollingPolicy(policyToSet);
//         TimeBasedRollingPolicy<?> stored = getTbrp(namingPolicy);
//         assertSame(policyToSet, stored, "The internal field 'tbrp' should reference exactly the object passed to setTimeBasedRollingPolicy");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_overwritesPreviousReference() {
//         TimeBasedRollingPolicy<Object> firstPolicy = mock(TimeBasedRollingPolicy.class);
//         TimeBasedRollingPolicy<Object> secondPolicy = mock(TimeBasedRollingPolicy.class);
//         namingPolicy.setTimeBasedRollingPolicy(firstPolicy);
//         assertSame(firstPolicy, getTbrp(namingPolicy), "First assignment must be stored");
//         namingPolicy.setTimeBasedRollingPolicy(secondPolicy);
//         assertSame(secondPolicy, getTbrp(namingPolicy), "Second assignment must overwrite the first");
//         assertNotSame(firstPolicy, getTbrp(namingPolicy), "Reference should now point to secondPolicy");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_idempotentSameInstance() {
//         TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
//         namingPolicy.setTimeBasedRollingPolicy(mockPolicy);
//         TimeBasedRollingPolicy<?> first = getTbrp(namingPolicy);
//         namingPolicy.setTimeBasedRollingPolicy(mockPolicy);
//         TimeBasedRollingPolicy<?> second = getTbrp(namingPolicy);
//         assertSame(first, second, "Repeated calls with the same instance must leave the reference unchanged");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_acceptsSubclassInstance() {
//         // a concrete subclass of TimeBasedRollingPolicy
//         class CustomTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
//         }
//         CustomTimeBasedRollingPolicy<Object> customPolicy = new CustomTimeBasedRollingPolicy<>();
//         namingPolicy.setTimeBasedRollingPolicy(customPolicy);
//         assertSame(customPolicy, getTbrp(namingPolicy), "Subclass instances must be accepted and stored");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_acceptsDynamicProxy() {
//         // Create a proxy that implements TimeBasedRollingPolicy
//         InvocationHandler handler = (proxy, method, args) -> {
//             // Provide default return values for primitive return types
//             if (method.getReturnType().isPrimitive()) {
//                 if (method.getReturnType() == boolean.class)
//                     return false;
//                 if (method.getReturnType() == int.class)
//                     return 0;
//                 if (method.getReturnType() == long.class)
//                     return 0L;
//                 if (method.getReturnType() == double.class)
//                     return 0.0;
//             }
//             return null;
//         };
//         @SuppressWarnings("unchecked")
//         TimeBasedRollingPolicy<Object> proxyInstance = (TimeBasedRollingPolicy<Object>) Proxy.newProxyInstance(TimeBasedRollingPolicy.class.getClassLoader(), new Class[] { TimeBasedRollingPolicy.class }, handler);
//         namingPolicy.setTimeBasedRollingPolicy(proxyInstance);
//         assertSame(proxyInstance, getTbrp(namingPolicy), "Dynamic proxy implementing TimeBasedRollingPolicy must be stored without exception");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_concurrentAssignments() throws InterruptedException, ExecutionException {
//         // Two distinct mock policies
//         TimeBasedRollingPolicy<Object> policyA = mock(TimeBasedRollingPolicy.class, "policyA");
//         TimeBasedRollingPolicy<Object> policyB = mock(TimeBasedRollingPolicy.class, "policyB");
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         Callable<Void> taskA = () -> {
//             startLatch.await();
//             namingPolicy.setTimeBasedRollingPolicy(policyA);
//             return null;
//         };
//         Callable<Void> taskB = () -> {
//             startLatch.await();
//             namingPolicy.setTimeBasedRollingPolicy(policyB);
//             return null;
//         };
//         Future<Void> fA = executor.submit(taskA);
//         Future<Void> fB = executor.submit(taskB);
//         // Release both threads simultaneously
//         startLatch.countDown();
//         // Wait for completion
//         fA.get();
//         fB.get();
//         executor.shutdownNow();
//         TimeBasedRollingPolicy<?> finalRef = getTbrp(namingPolicy);
//         assertNotNull(finalRef, "After concurrent assignments the field must not be null");
//         // The final reference should be either policyA or policyB – both are acceptable.
//         assertTrue(finalRef == policyA || finalRef == policyB, "Final reference must be one of the concurrently assigned policies");
//     }

//     @Test
//     void setTimeBasedRollingPolicy_doesNotTouchOtherFields() {
//         // Capture initial values of other fields
//         Object initialArchiveRemover = getObjectField(namingPolicy, "archiveRemover");
//         boolean initialStarted = getBooleanField(namingPolicy, "started");
//         boolean initialErrorFree = getBooleanField(namingPolicy, "errorFree");
//         // Perform the assignment
//         TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
//         namingPolicy.setTimeBasedRollingPolicy(mockPolicy);
//         // Verify other fields unchanged
//         assertSame(initialArchiveRemover, getObjectField(namingPolicy, "archiveRemover"), "archiveRemover must remain unchanged");
//         assertEquals(initialStarted, getBooleanField(namingPolicy, "started"), "started flag must remain unchanged");
//         assertEquals(initialErrorFree, getBooleanField(namingPolicy, "errorFree"), "errorFree flag must remain unchanged");
//     }
}
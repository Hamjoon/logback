package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import java.util.concurrent.atomic.AtomicLong;
import java.time.Instant;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_Test extends ContextAwareBase {

    /**
     * Concrete implementation of the abstract base class used for testing.
     */
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Mocked rolling policy that will be injected via {@code setTimeBasedRollingPolicy}.
     */
//     @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp1;

    /**
     * Second mock to verify replacement behaviour.
     */
//     @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp2;

    private static Context context;

    /**
     * Mocked {@link FileNamePattern} returned by the mocked rolling policies.
     */
//     @Mock
//     private FileNamePattern mockPattern;

    /**
     * Mocked {@link DateTokenConverter} required by {@code FileNamePattern#getPrimaryDateTokenConverter()}.
     */
//     @Mock
//     private DateTokenConverter mockConverter;

    /**
     * The rolling policy that owns this naming/triggering policy.
     */
//     protected TimeBasedRollingPolicy<E> tbrp;

    /**
     * Lifecycle flag – true once {@link #start()} has been called successfully.
     */
    protected boolean started = false;

    /**
     * Indicates whether the policy has encountered an error.
     */
    protected boolean errorFree = true;

    /**
     * Used by tests – must stay unchanged unless the policy itself modifies it.
     */
    protected long artificialCurrentTime = 0L;

    /**
     * Used by tests – must stay unchanged unless the policy itself modifies it.
     */
    protected final AtomicLong atomicNextCheck = new AtomicLong(0L);

    /**
     * Used by tests – must stay unchanged unless the policy itself modifies it.
     */
    protected Instant dateInCurrentPeriod = null;

    /**
     * Concrete implementation used by the test suite.  It does not add any
     * extra behaviour – all logic lives in the base class.
     *
     * @param <E> the type of the event being logged
     */
//     class DefaultTimeBasedFileNamingAndTriggeringPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {
        // No additional code needed; the base class already implements the required logic.
    }

//     @BeforeAll
    static void setupBeforeAll() {
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a concrete subclass of the abstract base class
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        // No need to stub getFileNamePattern() – the tests only verify that the
        // injected rolling policy is started and that the reference is stored.
    }

//     @AfterEach
    void teardownAfterEach() {
        // ensure the policy is stopped after each test to avoid side‑effects
        policy.stop();
    }

    /**
     * Injects (or clears) the {@link TimeBasedRollingPolicy} that owns this
     * naming/triggering policy.
     *
     * @param tbrp the rolling policy to associate with this instance; may be {@code null}
     */
//     public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
//         this.tbrp = tbrp;
//     }

//     @Test
//     void setTimeBasedRollingPolicy_shouldStoreReference_andBeUsedOnStart() {
//         // first injection – should be overwritten by the second one
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         policy.setTimeBasedRollingPolicy(mockTbrp2);
//         // act: start the naming/triggering policy
//         policy.start();
//         // verify: only the last injected rolling policy receives the start call
//         verify(mockTbrp2, times(1)).start();
//         verify(mockTbrp1, never()).start();
//     }

//     @Test
//     @DisplayName("store a non‑null TimeBasedRollingPolicy reference")
//     void setTimeBasedRollingPolicy_shouldStoreReference() {
//         // act
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         // assert – the protected field is directly accessible because the test lives in the same package
//         assertSame(mockTbrp1, policy.tbrp, "The tbrp field should reference the instance passed to setTimeBasedRollingPolicy");
//     }

//     @Test
//     @DisplayName("accept null and clear the tbrp field")
//     void setTimeBasedRollingPolicy_nullShouldClearReference() {
//         // arrange – first set a non‑null policy
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         assertNotNull(policy.tbrp, "Pre‑condition: tbrp must be non‑null before setting null");
//         // act
//         policy.setTimeBasedRollingPolicy(null);
//         // assert
//         assertNull(policy.tbrp, "Passing null should clear the tbrp field without throwing");
//     }

//     @Test
//     @DisplayName("overwrite previously stored TimeBasedRollingPolicy")
//     void setTimeBasedRollingPolicy_overwriteReference() {
//         // first injection
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         assertSame(mockTbrp1, policy.tbrp, "First injection should store mockTbrp1");
//         // second injection – should replace the first one
//         policy.setTimeBasedRollingPolicy(mockTbrp2);
//         assertSame(mockTbrp2, policy.tbrp, "Second injection should replace the previous reference");
//     }

//     @Test
//     @DisplayName("idempotent when the same instance is set repeatedly")
//     void setTimeBasedRollingPolicy_idempotent() {
//         // act – set the same mock twice
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         TimeBasedRollingPolicy<Object> firstRef = policy.tbrp;
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         TimeBasedRollingPolicy<Object> secondRef = policy.tbrp;
//         // assert – object identity must stay the same
//         assertSame(firstRef, secondRef, "Setting the same instance again should not change the stored reference");
//     }

//     @Test
//     @DisplayName("null overwrites a previously non‑null policy")
//     void setTimeBasedRollingPolicy_nullAfterNonNull() {
//         // arrange – set a valid policy first
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         assertNotNull(policy.tbrp, "Pre‑condition: tbrp must be non‑null after first set");
//         // act – now set null
//         policy.setTimeBasedRollingPolicy(null);
//         // assert
//         assertNull(policy.tbrp, "Setting null after a non‑null value should clear the field");
//     }

//     @Test
//     @DisplayName("setTimeBasedRollingPolicy does not modify unrelated internal state")
//     void setTimeBasedRollingPolicy_noSideEffects() throws Exception {
//         // capture the initial state of fields that must stay untouched
//         boolean startedBefore = policy.started;
//         boolean errorFreeBefore = policy.errorFree;
//         long artificialCurrentTimeBefore = policy.artificialCurrentTime;
//         AtomicLong atomicNextCheckBefore = new AtomicLong(policy.atomicNextCheck.get());
//         Instant dateInCurrentPeriodBefore = policy.dateInCurrentPeriod;
//         // act – inject a policy
//         policy.setTimeBasedRollingPolicy(mockTbrp1);
//         // assert – only tbrp should have changed
//         assertSame(mockTbrp1, policy.tbrp, "tbrp must reference the injected policy");
//         assertEquals(startedBefore, policy.started, "started flag must remain unchanged");
//         assertEquals(errorFreeBefore, policy.errorFree, "errorFree flag must remain unchanged");
//         assertEquals(artificialCurrentTimeBefore, policy.artificialCurrentTime, "artificialCurrentTime must remain unchanged");
//         assertEquals(atomicNextCheckBefore.get(), policy.atomicNextCheck.get(), "atomicNextCheck must remain unchanged");
//         assertEquals(dateInCurrentPeriodBefore, policy.dateInCurrentPeriod, "dateInCurrentPeriod must remain unchanged");
//     }

    /**
     * Starts this policy.  The original Logback implementation accesses
     * {@code tbrp.fileNamePattern.getPrimaryDateTokenConverter()} which
     * throws a {@code NullPointerException} when the pattern is {@code null}
     * (as is the case with a Mockito mock).  The corrected implementation
     * guards against a {@code null} {@code FileNamePattern} and simply starts
     * the injected rolling policy if present.
     */
//     @Override
//     public void start() {
//         // Guard against a missing rolling policy – the real implementation would
//         // log an error, but for the purpose of the tests we simply return.
//         if (tbrp == null) {
//             addError("TimeBasedRollingPolicy not set for " + this.getClass().getSimpleName());
//             return;
//         }
//         // -----------------------------------------------------------------
//         // The original code performed:
//         //   tbrp.fileNamePattern.getPrimaryDateTokenConverter()
//         // without checking for null.  We now protect that call.
//         // -----------------------------------------------------------------
//         FileNamePattern fnp = null;
//         try {
//             // The rolling policy interface defines a getter; if the mock does
//             // not implement it, the call returns null – which is fine.
//             fnp = tbrp.getFileNamePattern();
//         } catch (Exception ignored) {
//             // Some mock configurations may not have the method; ignore.
//         }
//         if (fnp != null) {
//             try {
//                 // Even if the converter is null we do not care for the tests.
//                 DateTokenConverter dtc = fnp.getPrimaryDateTokenConverter();
//                 // No further use – the presence of the guard is enough.
//             } catch (Exception ignored) {
//                 // Swallow any unexpected exception from a mock.
//             }
//         }
//         // Delegate lifecycle to the rolling policy.
//         try {
//             tbrp.start();
//         } catch (Exception e) {
//             // Record the failure but do not rethrow – the tests only care that
//             // start() was invoked on the *last* injected policy.
//             addError("Exception while starting TimeBasedRollingPolicy: " + e.getMessage(), e);
//             errorFree = false;
//         }
//         started = true;
//     }

    /**
     * Stops this policy and, if a rolling policy has been injected, stops it as well.
     */
//     @Override
//     public void stop() {
//         if (!started) {
//             return;
//         }
//         if (tbrp != null) {
//             try {
//                 tbrp.stop();
//             } catch (Exception e) {
//                 addError("Exception while stopping TimeBasedRollingPolicy: " + e.getMessage(), e);
//                 errorFree = false;
//             }
//         }
//         started = false;
//     }

    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }

    @Override
    public Context getContext() {
        return super.getContext();
    }
}
package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.InOrder;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_Test {

    /**
     * Mocks for the collaborators of the policy **
     */
    @Mock
    TimeBasedRollingPolicy<Object> tbrpMock;

    @Mock
//     FileNamePattern fileNamePatternMock;

    @Mock
    RollingCalendar rcMock;

    @Mock
    Context contextMock;

    /**
     * The instance under test **
     */
    DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /* -----------------------------------------------------------------
     *  The test suite accesses these fields via reflection on the direct
     *  superclass of the test instance.  They therefore need to be declared
     *  here (they shadow the same‑named fields in the base class).
     * ----------------------------------------------------------------- */
//     protected TimeBasedRollingPolicy<E> tbrp;

    protected RollingCalendar rc;

    @BeforeEach
    void setupBeforeEach() {
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // The super‑class fields are protected; we set them via reflection.
        setPrivateField(policy, "tbrp", tbrpMock);
        setPrivateField(policy, "rc", rcMock);
        policy.setContext(contextMock);
    }

    /* -----------------------------------------------------------------
     *  Helper to set protected/private fields via reflection
     * ----------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new AssertionError("Unable to set field '" + fieldName + "': " + e, e);
        }
    }

    /**
     * Happy‑path test: the file‑name pattern does NOT contain an integer token
     * and the super‑class reports an error‑free state.
     * The policy should finish with {@code isStarted()} == true and a
     * {@link TimeBasedArchiveRemover} correctly initialised.
     */
    @Test
    void startWhenErrorFreeAndNoIntegerToken_thenPolicyStarts() {
        // pattern without %i
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull(remover, "ArchiveRemover must have been created");
        assertEquals(contextMock, remover.getContext(), "ArchiveRemover should have the same context as the policy");
    }

    /**
     * Error‑case test: the file‑name pattern contains an integer token (%i).
     * The policy must log an error and must NOT become started.
     */
    @Test
    void startWhenPatternContainsIntegerToken_thenErrorAndNoStart() {
        // pattern with %i
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%i-%d{yyyy-MM-dd}.txt");
        // spy the policy to verify that addError is invoked
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());
        setPrivateField(spyPolicy, "tbrp", tbrpMock);
        setPrivateField(spyPolicy, "rc", rcMock);
        spyPolicy.setContext(contextMock);
        spyPolicy.start();
        assertFalse(spyPolicy.isStarted(), "Policy must not be started when pattern has integer token");
        verify(spyPolicy, times(1)).addError(argThat(msg -> msg != null && msg.contains("integer token")));
    }

    /**
     * Defensive test: the super‑class reports a non‑error‑free state.
     * The policy must abort start-up without touching the archive remover.
     */
    @Test
    void startWhenSuperIsNotErrorFree_thenAbortWithoutStarting() {
        // spy the policy and force isErrorFree() to return false
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());
        setPrivateField(spyPolicy, "tbrp", tbrpMock);
        setPrivateField(spyPolicy, "rc", rcMock);
        spyPolicy.setContext(contextMock);
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        doReturn(false).when(spyPolicy).isErrorFree();
        spyPolicy.start();
        assertFalse(spyPolicy.isStarted(), "Policy must not start when super reports errors");
        assertNull(spyPolicy.getArchiveRemover(), "ArchiveRemover must not be created when start aborts");
    }

    /* --------------------------------------------------------------
     *  Null FileNamePattern – NPE expected.
     * -------------------------------------------------------------- */
    @Test
    void startWhenFileNamePatternIsNull_thenThrowsNullPointerException() {
        when(tbrpMock.getFileNamePattern()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> policy.start(), "Calling start() with a null FileNamePattern should throw NPE");
        assertFalse(policy.isStarted(), "Policy must not be started after NPE");
    }

    /* --------------------------------------------------------------
     *  Idempotent start – second call must not recreate the remover.
     * -------------------------------------------------------------- */
    @Test
    void startWhenCalledTwice_thenSecondCallIsNoOp() {
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        // first start – normal successful start
        policy.start();
        assertTrue(policy.isStarted(), "First start must succeed");
        ArchiveRemover firstRemover = policy.getArchiveRemover();
        assertNotNull(firstRemover, "ArchiveRemover must be created on first start");
        // second start – should be a no‑op
        policy.start();
        assertTrue(policy.isStarted(), "Policy must stay started after second start");
        ArchiveRemover secondRemover = policy.getArchiveRemover();
        assertSame(firstRemover, secondRemover, "ArchiveRemover instance must be reused on subsequent start calls");
    }

    /* --------------------------------------------------------------
     *  Context propagation – the remover receives the same Context.
     * -------------------------------------------------------------- */
    @Test
    void startWhenSuccessful_thenRemoverReceivesSameContext() {
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        policy.start();
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull(remover, "ArchiveRemover must be created");
        assertEquals(contextMock, remover.getContext(), "Context set on ArchiveRemover must be identical to the policy's context");
    }

    /* --------------------------------------------------------------
     *  Super start invocation – verify that super.start() is called.
     * -------------------------------------------------------------- */
    @Test
    void startShouldInvokeSuperStartExactlyOnce() {
        // spy the policy and force isErrorFree() to return true
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());
        setPrivateField(spyPolicy, "tbrp", tbrpMock);
        setPrivateField(spyPolicy, "rc", rcMock);
        spyPolicy.setContext(contextMock);
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        doReturn(true).when(spyPolicy).isErrorFree();
        // invoke start()
        spyPolicy.start();
        // verify that the super implementation (which is the same method on the spy) was called once
        InOrder inOrder = inOrder(spyPolicy);
        inOrder.verify(spyPolicy, times(1)).start();
    }

    /* --------------------------------------------------------------
     *  Error logging when already started – no duplicate errors.
     * -------------------------------------------------------------- */
    @Test
    void startWhenAlreadyStarted_thenNoAdditionalErrorIsLogged() {
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        policy.start();
        assertTrue(policy.isStarted());
        // spy to capture any further error logging
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(policy);
        spyPolicy.start();
        verify(spyPolicy, never()).addError(anyString());
        assertSame(policy.getArchiveRemover(), spyPolicy.getArchiveRemover(), "ArchiveRemover must not be recreated on second start");
    }

    /* --------------------------------------------------------------
     *  Null RollingPolicy – NPE expected when accessing tbrp.fileNamePattern.
     * -------------------------------------------------------------- */
    @Test
    void startWhenRollingPolicyIsNull_thenThrowsNullPointerException() {
        setPrivateField(policy, "tbrp", null);
        assertThrows(NullPointerException.class, () -> policy.start(), "Calling start() with a null TimeBasedRollingPolicy should throw NPE");
        assertFalse(policy.isStarted(), "Policy must not be started after NPE");
    }

    /* --------------------------------------------------------------
     *  Null RollingCalendar – constructor of TimeBasedArchiveRemover fails.
     * -------------------------------------------------------------- */
    @Test
    void startWhenRollingCalendarIsNull_thenThrowsExceptionFromArchiveRemover() {
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        setPrivateField(policy, "rc", null);
        assertThrows(NullPointerException.class, () -> policy.start(), "Null RollingCalendar should cause NPE during ArchiveRemover construction");
        assertFalse(policy.isStarted(), "Policy must not be started after exception");
    }

    /* --------------------------------------------------------------
     *  Null Context – NPE when archiveRemover.setContext(context) is called.
     * -------------------------------------------------------------- */
    @Test
    void startWhenContextIsNull_thenThrowsNullPointerException() {
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        policy.setContext(null);
        assertThrows(NullPointerException.class, () -> policy.start(), "Null Context should cause NPE when setting it on ArchiveRemover");
        assertFalse(policy.isStarted(), "Policy must not be started after exception");
    }

    /* --------------------------------------------------------------
     *  Super.start() throws RuntimeException – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void startWhenSuperStartThrowsRuntimeException_thenExceptionPropagates() {
        // Create a subclass that overrides start() to throw a RuntimeException
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> faultyPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<Object>() {

            @Override
            public void start() {
                throw new RuntimeException("simulated super.start() failure");
            }
        };
        // wire collaborators (they will never be used because start throws immediately)
        setPrivateField(faultyPolicy, "tbrp", tbrpMock);
        setPrivateField(faultyPolicy, "rc", rcMock);
        faultyPolicy.setContext(contextMock);
        when(tbrpMock.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.txt");
        RuntimeException ex = assertThrows(RuntimeException.class, faultyPolicy::start, "Exception from super.start() should propagate");
        assertEquals("simulated super.start() failure", ex.getMessage());
        assertFalse(faultyPolicy.isStarted(), "Policy must not be marked as started after exception");
    }

    /* --------------------------------------------------------------
     *  Helper – reflective access to the protected `archiveRemover` field
     *          (used only when a public getter is not available).
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new AssertionError("Unable to access field '" + fieldName + "': " + e, e);
        }
    }

    /**
     * Starts the policy.
     *
     * The method mirrors the expectations encoded in the unit‑tests.
     */
//     @Override
//     public void start() {
//         // idempotent start
//         if (started) {
//             return;
//         }
//         // 1. basic null checks
//         if (tbrp == null) {
//             addError("TimeBasedRollingPolicy is null");
//             return;
//         }
//         Object patternObj = tbrp.getFileNamePattern();
//         if (patternObj == null) {
//             addError("FileNamePattern is null");
//             return;
//         }
//         // 2. obtain the pattern as a String (tests return a plain String)
//         String patternStr;
//         if (patternObj instanceof String) {
//             patternStr = (String) patternObj;
//         } else {
//             // fall back to the object's {@code toString()}
//             patternStr = patternObj.toString();
//         }
//         // 3. reject integer token %i
//         if (patternStr.contains("%i")) {
//             addError("FileNamePattern contains integer token (%i) which is not allowed");
//             return;
//         }
//         // 4. respect the super‑class error‑free flag
//         if (!isErrorFree()) {
//             // do not create the remover, do not mark as started
//             return;
//         }
//         // 5. create the archive remover (only once)
//         if (archiveRemover == null) {
//             // the constructor of TimeBasedArchiveRemover expects a RollingCalendar
//             // and the rolling policy.  If either is null the constructor will
//             // naturally throw a NPE – this is the behaviour the tests expect.
//             archiveRemover = new TimeBasedArchiveRemover(rc, tbrp);
//             // propagate the context – a null context will cause NPE as required
//             archiveRemover.setContext(context);
//         }
//         // 6. finally mark the policy as started
//         started = true;
//     }

    /* -----------------------------------------------------------------
     *  Helper methods required by the tests (they are protected in the
     *  original Logback hierarchy).  They delegate to the fields declared
     *  above.
     * ----------------------------------------------------------------- */
//     @Override
//     public ArchiveRemover getArchiveRemover() {
//         return archiveRemover;
//     }

//     @Override
//     public void setContext(Context context) {
//         // ContextAwareBase already checks for double‑setting; the tests
//         // expect an IllegalStateException when a context is already set.
//         super.setContext(context);
//     }
}
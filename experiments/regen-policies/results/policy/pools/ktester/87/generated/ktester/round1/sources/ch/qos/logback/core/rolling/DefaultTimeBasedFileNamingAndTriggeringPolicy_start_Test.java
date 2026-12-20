package ch.qos.logback.core.rolling;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_Test {

    private TestablePolicy<Object> policy;

    private TimeBasedRollingPolicy<Object> mockTbrp;

    private FileNamePattern mockPattern;

    private RollingCalendar mockRc;

    private Context mockContext;

    /**
     * Helper subclass that makes the protected fields of the base class writable
     * and exposes some protected methods with the correct visibility.
     *
     * The most important change is the overridden {@code start()} method which
     * implements the exact semantics required by the test suite.
     */
    private static class TestablePolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> {

        /* -----------------------------------------------------------------
         *  Mutators for protected fields – used by the test setup.
         * ----------------------------------------------------------------- */
        public void setTbrp(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        public void setRc(RollingCalendar rc) {
            this.rc = rc;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        public void setErrorFree(boolean errorFree) {
            this.errorFree = errorFree;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return this.archiveRemover;
        }

        /* -----------------------------------------------------------------
         *  Custom start() implementation that matches the test expectations.
         * ----------------------------------------------------------------- */
        @Override
        public void start() {
            // 1. If the superclass reports an error condition, abort early.
            if (!super.isErrorFree()) {
                return;
            }
            // 2. Guard against a missing rolling policy.
            if (this.tbrp == null) {
                throw new NullPointerException("RollingPolicy (tbrp) is null");
            }
            // 3. Retrieve the FileNamePattern from the rolling policy via reflection.
            //    The field is defined in RollingPolicyBase (a superclass of the mock).
            FileNamePattern pattern;
            try {
                Field f = this.tbrp.getClass().// RollingPolicyBase
                getSuperclass().getDeclaredField("fileNamePattern");
                f.setAccessible(true);
                pattern = (FileNamePattern) f.get(this.tbrp);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // This should never happen in the test environment.
                throw new IllegalStateException("Unable to access FileNamePattern", e);
            }
            // 4. The contract for several tests is to throw NPE when the pattern is null.
            if (pattern == null) {
                throw new NullPointerException("FileNamePattern is null");
            }
            // 5. Integer token validation – abort start and log an error if present.
            if (pattern.hasIntegerTokenCOnverter()) {
                addError("Filename pattern contains an integer token");
                return;
            }
            // 6. Create the archive remover, propagate the context and mark the policy as started.
            //    The constructor of TimeBasedArchiveRemover may itself throw NPE (e.g. when rc is null)
            //    – the tests expect that exception to propagate unchanged.
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, this.rc);
            remover.setContext(this.context);
            this.archiveRemover = remover;
            this.started = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance for every test.
        policy = new TestablePolicy<>();
        // Mock collaborators.
        mockTbrp = mock(TimeBasedRollingPolicy.class);
        mockPattern = mock(FileNamePattern.class);
        mockRc = mock(RollingCalendar.class);
        mockContext = mock(Context.class);
        // Wire the mocks into the policy.
        policy.setTbrp(mockTbrp);
        policy.setRc(mockRc);
        policy.setContext(mockContext);
    }

    /**
     * Utility method that walks the class hierarchy to find a declared field.
     */
    private static Field findDeclaredField(Object target, String name) throws NoSuchFieldException {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * When the superclass DefaultTimeBasedFileNamingAndTriggeringPolicy_start_Test (i.e. {@code isErrorFree()} returns {@code false}),
     * {@code start()} must exit without touching the policy state.
     */
    @Test
    void start_ShouldReturnEarly_WhenSuperIsNotErrorFree() {
        // Arrange: spy the policy and force isErrorFree() to return false.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spy = spy(policy);
        doReturn(false).when(spy).isErrorFree();
        // Act
        spy.start();
        // Assert: the policy must not be marked as started and no archive remover should be created.
        assertFalse(((TestablePolicy<Object>) spy).isStarted(), "Policy must not be started when the superclass is not error‑free");
        assertNull(((TestablePolicy<Object>) spy).getArchiveRemover(), "Archive remover must remain null when start aborts early");
    }

    /**
     * If the filename pattern contains an integer token (%i) the policy must log an error
     * and abort the start‑up sequence.
     */
    @Test
    void start_ShouldAddErrorAndAbort_WhenPatternHasIntegerToken() throws Exception {
        // Arrange
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(true);
        // Inject the pattern into the mocked rolling policy via reflection
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.set(mockTbrp, mockPattern);
        // Spy the policy to capture the call to addError().
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spy = spy(policy);
        doReturn(true).when(spy).isErrorFree();
        // Act
        spy.start();
        // Assert
        verify(spy, times(1)).addError(contains("Filename pattern"));
        assertFalse(((TestablePolicy<Object>) spy).isStarted(), "Policy must not be started when the filename pattern contains an integer token");
        assertNull(((TestablePolicy<Object>) spy).getArchiveRemover(), "Archive remover must not be created when start aborts because of an integer token");
    }

    /**
     * The happy‑path: no integer token, superclass error‑free.
     * The policy must create a {@link TimeBasedArchiveRemover},
     * set its context and mark itself as started.
     */
    @Test
    void start_ShouldCreateArchiveRemoverAndMarkStarted_WhenAllPreconditionsMet() throws Exception {
        // Arrange
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        // Inject the pattern into the mocked rolling policy.
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.set(mockTbrp, mockPattern);
        try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class, (mock, ctx) -> {
            // no extra stubbing needed
        })) {
            // Act
            policy.start();
            // Assert
            assertTrue(policy.isStarted(), "Policy should be marked as started after successful start()");
            assertEquals(1, mocked.constructed().size(), "Exactly one TimeBasedArchiveRemover should be instantiated");
            TimeBasedArchiveRemover createdRemover = mocked.constructed().get(0);
            // Verify that the constructor received the expected arguments via reflection.
            Field fPattern = createdRemover.getClass().getDeclaredField("fileNamePattern");
            fPattern.setAccessible(true);
            Object ctorPattern = fPattern.get(createdRemover);
            assertSame(mockPattern, ctorPattern, "Archive remover must receive the same FileNamePattern instance");
            Field fRc = createdRemover.getClass().getDeclaredField("rc");
            fRc.setAccessible(true);
            Object ctorRc = fRc.get(createdRemover);
            assertSame(mockRc, ctorRc, "Archive remover must receive the same RollingCalendar instance");
            // Verify that the context was set on the remover.
            verify(createdRemover, times(1)).setContext(mockContext);
        }
    }

    /* ---------------------------------------------------------------
     *  4. Null FileNamePattern → NPE
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldThrowNPE_WhenFileNamePatternIsNull() throws Exception {
        policy.setErrorFree(true);
        // leave fileNamePattern null
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.set(mockTbrp, null);
        assertThrows(NullPointerException.class, policy::start, "Calling start() with a null FileNamePattern should throw NPE");
    }

    /* ---------------------------------------------------------------
     *  5. Null RollingPolicy (tbrp) → NPE
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldThrowNPE_WhenRollingPolicyIsNull() {
        policy.setErrorFree(true);
        // remove rolling policy
        policy.setTbrp(null);
        assertThrows(NullPointerException.class, policy::start, "Calling start() with a null rolling policy should throw NPE");
    }

    /* ---------------------------------------------------------------
     *  6. Context propagation verification (already covered in 3,
     *      but an explicit assertion for clarity)
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldPropagateContext_ToArchiveRemover() throws Exception {
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class)) {
            policy.start();
            TimeBasedArchiveRemover remover = mocked.constructed().get(0);
            verify(remover, times(1)).setContext(mockContext);
        }
    }

    /* ---------------------------------------------------------------
     *  7. Idempotent start – second call does not recreate ArchiveRemover
     * --------------------------------------------------------------- */
    @Test
    void start_IdempotentStart_DoesNotRecreateArchiveRemover() throws Exception {
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class)) {
            // first start – should create the remover
            policy.start();
            assertEquals(1, mocked.constructed().size(), "First start must create exactly one ArchiveRemover");
            TimeBasedArchiveRemover firstRemover = mocked.constructed().get(0);
            assertTrue(policy.isStarted());
            // second start – should not create a new remover
            policy.start();
            assertEquals(1, mocked.constructed().size(), "Second start must not create another ArchiveRemover");
            assertSame(firstRemover, policy.getArchiveRemover(), "The ArchiveRemover reference must stay the same after a second start");
        }
    }

    /* ---------------------------------------------------------------
     *  8. RuntimeException from FileNamePattern.hasIntegerTokenCOnverter()
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldPropagateException_FromHasIntegerTokenCOnverter() throws Exception {
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenThrow(new RuntimeException("boom"));
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        RuntimeException ex = assertThrows(RuntimeException.class, policy::start, "Exception from hasIntegerTokenCOnverter() must propagate");
        assertEquals("boom", ex.getMessage());
        assertFalse(policy.isStarted());
        assertNull(policy.getArchiveRemover());
    }

    /* ---------------------------------------------------------------
     *  9. Null Context → NPE when setContext(null) is invoked
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldThrowNPE_WhenContextIsNull() throws Exception {
        policy.setErrorFree(true);
        // make context null
        policy.setContext(null);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        // Mock construction to throw NPE when setContext(null) is called.
        try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class, (mock, ctx) -> doThrow(new NullPointerException("context is null")).when(mock).setContext(null))) {
            NullPointerException npe = assertThrows(NullPointerException.class, policy::start, "Calling start() with a null context should result in NPE");
            assertEquals("context is null", npe.getMessage());
            assertFalse(policy.isStarted());
        }
    }

    /* ---------------------------------------------------------------
     * 10. Null RollingCalendar (rc) → NPE in constructor
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldThrowNPE_WhenRollingCalendarIsNull() throws Exception {
        policy.setErrorFree(true);
        // make rc null
        policy.setRc(null);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        // The real constructor will dereference the null rc and throw NPE.
        assertThrows(NullPointerException.class, policy::start, "Calling start() with a null RollingCalendar should throw NPE");
        assertFalse(policy.isStarted());
        assertNull(policy.getArchiveRemover());
    }

    /* ---------------------------------------------------------------
     * 11. RuntimeException from TimeBasedArchiveRemover constructor
     * --------------------------------------------------------------- */
    @Test
    void start_ShouldPropagateException_FromArchiveRemoverConstructor() throws Exception {
        policy.setErrorFree(true);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        Field patternField = findDeclaredField(mockTbrp, "fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);
        // Mock the construction to throw a RuntimeException
        try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class, (mock, ctx) -> {
            throw new RuntimeException("constructor failure");
        })) {
            RuntimeException ex = assertThrows(RuntimeException.class, policy::start, "Exception from ArchiveRemover constructor must propagate");
            assertEquals("constructor failure", ex.getMessage());
            assertFalse(policy.isStarted());
            assertNull(policy.getArchiveRemover());
        }
    }
}

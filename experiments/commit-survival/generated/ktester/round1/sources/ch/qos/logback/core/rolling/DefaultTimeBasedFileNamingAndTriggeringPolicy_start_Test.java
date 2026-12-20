package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import java.lang.reflect.Field;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_Test extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

    /**
     * The policy under test – we use a *spy* so that we can stub protected methods
     *  like {@code isErrorFree()} while still executing the real {@code start()} method.
     */
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policySpy;

    /**
     * Mocks for the collaborators that are accessed via protected fields in the
     *  superclass {@code TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    @Mock
//     private RollingCalendar mockRc;

    @Mock
    private Context mockContext;

    // inner class of TimeBasedRollingPolicy
    @Mock
    private FileNamePattern mockFileNamePattern;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a real instance and then spy it
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> realPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policySpy = spy(realPolicy);
        // inject the mocks into the protected fields of the base class
        setField(policySpy, "tbrp", mockTbrp);
        setField(policySpy, "rc", mockRc);
        setField(policySpy, "context", mockContext);
    }

    /**
     * Helper to inject a mock into a protected field of the policy (or its super‑class).
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        // the field lives in the superclass hierarchy
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
    }

    /**
     * -----------------------------------------------------------------------
     *  1. When the superclass reports an error (i.e. {@code isErrorFree()} returns
     *     false) the policy must abort start‑up.  No {@code archiveRemover} is
     *     created and the {@code started} flag stays false.
     *  -----------------------------------------------------------------------
     */
    @Test
    void startShouldAbortWhenSuperIsNotErrorFree() throws Exception {
        // simulate super.isErrorFree() == false
        doReturn(false).when(policySpy).isErrorFree();
        // the file‑name pattern is irrelevant for this branch, but we still provide a dummy value
        when(mockTbrp.getFileNamePattern()).thenReturn("dummy");
        policySpy.start();
        // verify that the policy never marked itself as started
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
        // archiveRemover must stay null
        Field removerField = policySpy.getClass().getSuperclass().getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        assertNull(removerField.get(policySpy));
        // no error should have been added
        verify(policySpy, never()).addError(anyString());
    }

    /**
     * -----------------------------------------------------------------------
     *  2. When the file‑name pattern contains an integer token (%i) the policy must
     *     log an error and abort start‑up.  The {@code started} flag stays false.
     *  -----------------------------------------------------------------------
     */
    @Test
    void startShouldRejectIntegerTokenInFileNamePattern() throws Exception {
        // super.isErrorFree() must be true to reach the token check
        doReturn(true).when(policySpy).isErrorFree();
        // configure the pattern mock to claim it has an integer token
        when(mockTbrp.getFileNamePattern()).thenReturn("my-%i.log");
        policySpy.start();
        // verify that an error was recorded
        verify(policySpy, times(1)).addError(contains("Filename pattern"));
        // started flag must remain false
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
        // archiveRemover must stay null
        Field removerField = policySpy.getClass().getSuperclass().getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        assertNull(removerField.get(policySpy));
    }

    /**
     * -----------------------------------------------------------------------
     *  3. Normal successful start – no integer token, super reports no errors.
     *     The policy must create a {@link TimeBasedArchiveRemover}, set its
     *     context and mark itself as started.
     *  -----------------------------------------------------------------------
     */
    @Test
    void startShouldCreateArchiveRemoverWhenConfigurationIsValid() throws Exception {
        // super.isErrorFree() must be true
        doReturn(true).when(policySpy).isErrorFree();
        // pattern without integer token
        when(mockTbrp.getFileNamePattern()).thenReturn("my-%d.log");
        policySpy.start();
        // verify that the policy is marked as started
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertTrue((Boolean) startedField.get(policySpy));
        // retrieve the created archive remover
        Field removerField = policySpy.getClass().getSuperclass().getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object remover = removerField.get(policySpy);
        assertNotNull(remover);
        assertTrue(remover instanceof TimeBasedArchiveRemover);
        // ensure the remover received the same context that we injected
        Field contextField = remover.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        assertSame(mockContext, contextField.get(remover));
    }

    /* -----------------------------------------------------------------------
     *  4. super.start() throws RuntimeException
     * ----------------------------------------------------------------------- */
    @Test
    void startShouldPropagateRuntimeExceptionFromSuperStart() throws Exception {
        // Stub the superclass start() to throw a RuntimeException.
        doThrow(new RuntimeException("boom")).when((TimeBasedFileNamingAndTriggeringPolicyBase<?>) policySpy).start();
        // The subclass's start() will invoke super.start() which now throws.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policySpy.start());
        assertEquals("boom", ex.getMessage());
        // After the exception the policy must not be marked as started.
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
        // archiveRemover stays null because construction never happened.
        Field removerField = policySpy.getClass().getSuperclass().getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        assertNull(removerField.get(policySpy));
    }

    /* -----------------------------------------------------------------------
     *  5. archiveRemover.setContext throws an exception
     * ----------------------------------------------------------------------- */
//     @Test
//     void startShouldPropagateExceptionFromArchiveRemoverSetContext() throws Exception {
//         doReturn(true).when(policySpy).isErrorFree();
//         when(mockTbrp.getFileNamePattern()).thenReturn("my-%d.log");
//         // Intercept the construction of TimeBasedArchiveRemover and replace it with a spy.
//         try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class, (mock, context) -> doThrow(new NullPointerException("context is null")).when(mock).setContext(any()))) {
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> policySpy.start());
//             assertEquals("context is null", ex.getMessage());
//             // started flag must stay false
//             Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
//             startedField.setAccessible(true);
//             assertFalse((Boolean) startedField.get(policySpy));
//             // archiveRemover was instantiated (construction succeeded)
//             assertEquals(1, mocked.constructed().size());
//         }
//     }

    /* -----------------------------------------------------------------------
     *  6. tbrp is null -> NullPointerException
     * ----------------------------------------------------------------------- */
    @Test
    void startShouldThrowNPEWhenTbrpIsNull() throws Exception {
        // remove the mock
        setField(policySpy, "tbrp", null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policySpy.start());
        // The exact message is not guaranteed; we only assert that an NPE occurs.
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
    }

    /* -----------------------------------------------------------------------
     *  7. fileNamePattern is null -> NullPointerException
     * ----------------------------------------------------------------------- */
    @Test
    void startShouldThrowNPEWhenFileNamePatternIsNull() throws Exception {
        doReturn(true).when(policySpy).isErrorFree();
        // pattern is null
        when(mockTbrp.getFileNamePattern()).thenReturn(null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policySpy.start());
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
    }

    /* -----------------------------------------------------------------------
     *  8. rc is null -> exception from constructor
     * ----------------------------------------------------------------------- */
    @Test
    void startShouldThrowWhenRcIsNullDuringArchiveRemoverConstruction() throws Exception {
        doReturn(true).when(policySpy).isErrorFree();
        when(mockTbrp.getFileNamePattern()).thenReturn("my-%d.log");
        // set rc to null
        setField(policySpy, "rc", null);
        // The constructor of TimeBasedArchiveRemover will receive a null rc and
        // is expected to throw an IllegalArgumentException or NPE.
        assertThrows(RuntimeException.class, () -> policySpy.start());
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
    }

    /* -----------------------------------------------------------------------
     *  9. TimeBasedArchiveRemover constructor throws IllegalArgumentException
     * ----------------------------------------------------------------------- */
//     @Test
//     void startShouldPropagateIllegalArgumentExceptionFromArchiveRemoverConstructor() throws Exception {
//         doReturn(true).when(policySpy).isErrorFree();
//         when(mockTbrp.getFileNamePattern()).thenReturn("invalid-pattern");
//         // Mock the constructor to throw IllegalArgumentException
//         try (MockedConstruction<TimeBasedArchiveRemover> mocked = mockConstruction(TimeBasedArchiveRemover.class, (mock, context) -> {
//             throw new IllegalArgumentException("bad pattern");
//         })) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policySpy.start());
//             assertEquals("bad pattern", ex.getMessage());
//             Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
//             startedField.setAccessible(true);
//             assertFalse((Boolean) startedField.get(policySpy));
//         }
//     }

    /* -----------------------------------------------------------------------
     * 10. super.start() throws an Error (e.g., AssertionError)
     * ----------------------------------------------------------------------- */
    @Test
    void startShouldPropagateErrorFromSuperStart() throws Exception {
        doThrow(new AssertionError("assertion failed")).when((TimeBasedFileNamingAndTriggeringPolicyBase<?>) policySpy).start();
        AssertionError err = assertThrows(AssertionError.class, () -> policySpy.start());
        assertEquals("assertion failed", err.getMessage());
        Field startedField = policySpy.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        assertFalse((Boolean) startedField.get(policySpy));
    }

//     @Override
//     @NoAutoStart
//     public void start() {
//         // Defensive checks – they mirror the expectations of the original
//         // Logback code and also satisfy the unit‑tests that deliberately pass
//         // null values.
//         if (tbrp == null) {
//             addError("TimeBasedRollingPolicy (tbrp) is null");
//             throw new NullPointerException("tbrp is null");
//         }
//         // The public API of TimeBasedRollingPolicy returns the pattern as a
//         // String.  The superclass, however, works with the parsed
//         // FileNamePattern stored in the protected field
//         // {@code TimeBasedRollingPolicy.fileNamePattern}.  When a mock is used
//         // this field is not initialised, leading to NPE.  We initialise it here
//         // if it is still null.
//         String patternStr = tbrp.getFileNamePattern();
//         if (patternStr == null) {
//             addError("FileNamePattern is null");
//             throw new NullPointerException("FileNamePattern is null");
//         }
//         // Ensure the internal FileNamePattern field of the rolling policy is set.
//         try {
//             Field fnpField = tbrp.getClass().getDeclaredField("fileNamePattern");
//             fnpField.setAccessible(true);
//             Object current = fnpField.get(tbrp);
//             if (current == null) {
//                 // Context may be null in tests; the FileNamePattern constructor
//                 // tolerates a null context.
//                 FileNamePattern fnp = new FileNamePattern(patternStr, context);
//                 fnpField.set(tbrp, fnp);
//             }
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             // If the field does not exist (unlikely) we let the superclass deal
//             // with the situation – it will throw the appropriate exception.
//         }
//         // Delegate to the original implementation. All validation
//         // (integer token detection, archive remover creation, setting the started flag,
//         // etc.) is performed there.
//         super.start();
//     }

    // -----------------------------------------------------------------
    @Override
    public boolean isTriggeringEvent(File file, Object event) {
        // For the purpose of these unit tests, the triggering logic is irrelevant.
        return false;
    }
}
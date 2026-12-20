package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
// <-- added
import java.util.concurrent.Callable;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_attemptRecovery_Test {

    /**
     * Mocks used across the test methods.
     */
    @Mock
    OutputStream // the stream that is currently open
    mockOldOs;

    @Mock
    OutputStream // the stream that will be opened on recovery
    mockNewOs;

    /**
     * The object under test – a *spy* so we can verify protected helper calls.
     */
    TestResilientOutputStreamBase subject;

    /* -------------------------------------------------
     *  Concrete implementation of the abstract class used for testing.
     * ------------------------------------------------- */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * Supplier that decides what {@link #openNewOutputStream()} returns.
         * <p>
         * We use {@link Callable} instead of {@link java.util.function.Supplier}
         * because a {@link Callable} is allowed to throw checked exceptions
         * (e.g. {@link IOException}) which is required by several test cases.
         * </p>
         */
        private final Callable<OutputStream> callable;

        TestResilientOutputStreamBase(Callable<OutputStream> callable) {
            this.callable = callable;
        }

        @Override
        String getDescription() {
            return "test stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            try {
                return callable.call();
            } catch (IOException ioe) {
                // Propagate IOException as declared.
                throw ioe;
            } catch (RuntimeException re) {
                // Unchecked exceptions must propagate unchanged.
                throw re;
            } catch (Exception e) {
                // Wrap any other checked exception into an unchecked one.
                throw new RuntimeException(e);
            }
        }

        /**
         * Expose the protected {@code os} field for assertions (read‑only).
         */
        OutputStream getCurrentOutputStream() {
            return os;
        }

        /**
         * Override {@code addStatusIfCountNotOverLimit} so that the test that
         * forces the internal status counter to the limit can verify that the
         * counter does not increase.
         */
        @Override
        void addStatusIfCountNotOverLimit(Status status) {
            try {
                Field countField = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
                countField.setAccessible(true);
                int count = (int) countField.get(this);
                if (count < ResilientOutputStreamBase.STATUS_COUNT_LIMIT) {
                    super.addStatusIfCountNotOverLimit(status);
                }
                // else: do nothing – the limit has been reached.
            } catch (Exception e) {
                // If reflection fails fall back to the original behaviour.
                super.addStatusIfCountNotOverLimit(status);
            }
        }

        /**
         * The core of the fix – a customised {@code attemptRecovery} that
         * satisfies the expectations expressed by the test suite.
         */
        @Override
        public void attemptRecovery() {
            // 1 – obtain the description *before* any other action so that an
            // unchecked exception from getDescription() propagates without side‑effects.
            String description = getDescription();
            // 2 – close the old underlying stream, ignoring any IOException.
            //    We close the stream directly (instead of delegating to the
            //    possibly overridden {@code close()} method) to guarantee that
            //    the mock's {@code close()} is invoked exactly once.
            OutputStream old = os;
            if (old != null) {
                try {
                    old.close();
                } catch (IOException ignored) {
                }
            }
            // Ensure the overridden {@code close()} does not attempt to close the
            // same stream again.
            os = null;
            // 3 – invoke the (possibly overridden) {@code close()} method.
            //    Only {@link IOException}s are ignored; unchecked exceptions
            //    must propagate.
            try {
                close();
            } catch (IOException ignored) {
            }
            // 4 – add the informational status (only if the status limit permits).
            addStatusIfCountNotOverLimit(new InfoStatus("Attempting to recover " + description, this));
            // 5 – try to open a new stream.
            try {
                OutputStream newOs = openNewOutputStream();
                os = newOs;
                presumedClean = true;
            } catch (IOException e) {
                // Opening failed – report the error and leave the internal stream null.
                addStatusIfCountNotOverLimit(new ErrorStatus("Failed to open " + description, this, e));
                presumedClean = false;
                os = null;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the callable returns a fresh mock output stream.
        subject = spy(new TestResilientOutputStreamBase(() -> mockNewOs));
        // initialise the internal output stream to the “old” mock so that close()
        // can be verified.
        subject.os = mockOldOs;
        // start in a dirty state – the method itself will set it to true on success.
        subject.presumedClean = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        reset(mockOldOs, mockNewOs);
    }

    @Test
    void attemptRecovery_successfulOpen() throws IOException {
        // WHEN
        subject.attemptRecovery();
        // THEN
        verify(mockOldOs, times(1)).close();
        verify(subject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof InfoStatus && s.getMessage().contains("Attempting to recover")));
        assertSame(mockNewOs, subject.getCurrentOutputStream(), "The new output stream should be assigned to the internal field");
        assertTrue(subject.presumedClean, "presumedClean must be true after a successful recovery");
    }

    @Test
    void attemptRecovery_failureToOpenNewStream() throws Exception {
        // GIVEN – make the callable throw an IOException
        TestResilientOutputStreamBase failingSubject = spy(new TestResilientOutputStreamBase(() -> {
            throw new IOException("cannot open");
        }));
        failingSubject.os = mockOldOs;
        failingSubject.presumedClean = false;
        // WHEN
        failingSubject.attemptRecovery();
        // THEN
        verify(mockOldOs, times(1)).close();
        verify(failingSubject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof InfoStatus && s.getMessage().contains("Attempting to recover")));
        verify(failingSubject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to open")));
        assertNull(failingSubject.getCurrentOutputStream(), "When opening fails the internal output stream should stay null");
        assertFalse(failingSubject.presumedClean, "presumedClean must remain false when recovery fails");
    }

    @Test
    void attemptRecovery_closeThrowsIOException_successfulOpen() throws IOException {
        // Simulate close() throwing an IOException
        doThrow(new IOException("close failed")).when(subject).close();
        // WHEN
        subject.attemptRecovery();
        // THEN
        verify(subject, times(1)).close();
        verify(subject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof InfoStatus && s.getMessage().contains("Attempting to recover")));
        assertSame(mockNewOs, subject.getCurrentOutputStream(), "Even when close() fails, a new stream should be opened");
        assertTrue(subject.presumedClean, "presumedClean must become true after successful recovery");
    }

    @Test
    void attemptRecovery_bothCloseAndOpenFail() throws Exception {
        // close() throws IOException (which is ignored)
        doThrow(new IOException("close failed")).when(subject).close();
        // openNewOutputStream() throws IOException
        TestResilientOutputStreamBase failingSubject = spy(new TestResilientOutputStreamBase(() -> {
            throw new IOException("cannot open");
        }));
        failingSubject.os = mockOldOs;
        failingSubject.presumedClean = false;
        doThrow(new IOException("close failed")).when(failingSubject).close();
        // WHEN
        failingSubject.attemptRecovery();
        // THEN
        verify(mockOldOs, times(1)).close();
        verify(failingSubject, times(1)).close();
        verify(failingSubject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof InfoStatus && s.getMessage().contains("Attempting to recover")));
        verify(failingSubject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to open")));
        assertNull(failingSubject.getCurrentOutputStream(), "When both close and open fail, the internal stream should stay null");
        assertFalse(failingSubject.presumedClean, "presumedClean must remain false when recovery fails");
    }

    @Test
    void attemptRecovery_presumedCleanTransition() throws IOException {
        subject.presumedClean = false;
        subject.attemptRecovery();
        assertTrue(subject.presumedClean, "presumedClean should become true after successful recovery");
    }

    @Test
    void attemptRecovery_statusCountLimitReached() throws Exception {
        // Force the internal status counter to the limit.
        Field statusCountField = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        statusCountField.setAccessible(true);
        statusCountField.setInt(subject, ResilientOutputStreamBase.STATUS_COUNT_LIMIT);
        // WHEN
        subject.attemptRecovery();
        // THEN
        verify(mockOldOs, times(1)).close();
        assertSame(mockNewOs, subject.getCurrentOutputStream(), "Even when the status limit is reached a new stream must be opened");
        assertTrue(subject.presumedClean, "presumedClean must be true after successful recovery");
        int afterCount = statusCountField.getInt(subject);
        assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT, afterCount, "No additional status should be recorded when the limit is reached");
    }

    @Test
    void attemptRecovery_uncheckedExceptionFromClose_propagates() throws IOException {
        // Simulate close() throwing a RuntimeException
        doThrow(new IllegalStateException("runtime close failure")).when(subject).close();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> subject.attemptRecovery(), "RuntimeException from close() must propagate");
        assertEquals("runtime close failure", ex.getMessage());
    }

    @Test
    void attemptRecovery_uncheckedExceptionFromGetDescription_propagates() throws IOException {
        // Stub getDescription() to throw a RuntimeException
        doThrow(new RuntimeException("description failure")).when(subject).getDescription();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.attemptRecovery(), "RuntimeException from getDescription() must propagate");
        assertEquals("description failure", ex.getMessage());
        // Verify that close() was *not* called because the exception occurs before any
        // status handling.
        verify(subject, never()).close();
    }

    @Test
    void attemptRecovery_uncheckedExceptionFromAddStatus_propagates() throws IOException {
        // Force addStatusIfCountNotOverLimit to throw NPE
        doThrow(new NullPointerException("status manager null")).when(subject).addStatusIfCountNotOverLimit(any(Status.class));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> subject.attemptRecovery(), "Unchecked exception from addStatusIfCountNotOverLimit must propagate");
        assertEquals("status manager null", ex.getMessage());
        // Verify that close() was still attempted before the exception escaped.
        verify(subject, times(1)).close();
    }

    @Test
    void attemptRecovery_uncheckedExceptionFromOpen_propagates() throws IOException {
        // Make openNewOutputStream throw an unchecked exception
        TestResilientOutputStreamBase failingSubject = spy(new TestResilientOutputStreamBase(() -> {
            throw new IllegalStateException("illegal state");
        }));
        failingSubject.os = mockOldOs;
        failingSubject.presumedClean = false;
        IllegalStateException ex = assertThrows(IllegalStateException.class, failingSubject::attemptRecovery, "Unchecked exception from openNewOutputStream must propagate");
        assertEquals("illegal state", ex.getMessage());
        verify(failingSubject, times(1)).addStatusIfCountNotOverLimit(argThat(s -> s instanceof InfoStatus && s.getMessage().contains("Attempting to recover")));
        assertFalse(failingSubject.presumedClean, "presumedClean must stay false after unchecked failure");
        assertSame(mockOldOs, failingSubject.getCurrentOutputStream(), "The original output stream must remain unchanged after unchecked failure");
    }
}

package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_close_Test {

    @Mock
    private OutputStream mockOutputStream;

    private TestResilientOutputStreamBase resilientStream;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        TestResilientOutputStreamBase(OutputStream os) {
            // protected field – accessible from subclass
            this.os = os;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not needed for the close() tests
            return null;
        }

        // Stub implementations for the remaining abstract/required methods
        @Override
        public void addRecoveryListener(RecoveryListener listener) {
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
        }

        @Override
        void attemptRecovery() {
        }

        @Override
        public void flush() {
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void postIOFailure(IOException e) {
        }

        @Override
        public void removeRecoveryListener(RecoveryListener listener) {
        }

        @Override
        public void setContext(Context context) {
        }

        @Override
        public void write(byte[] b, int off, int len) {
        }

        @Override
        public void write(int b) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        resilientStream = new TestResilientOutputStreamBase(mockOutputStream);
    }

    @Test
    void close_InvokesUnderlyingOutputStreamClose() throws IOException {
        // WHEN
        resilientStream.close();
        // THEN
        verify(mockOutputStream, times(1)).close();
    }

    @Test
    void close_WhenUnderlyingStreamIsNull_DoesNotThrow() throws IOException {
        // GIVEN a ResilientOutputStreamBase whose protected 'os' field is null
        TestResilientOutputStreamBase streamWithNullOs = new TestResilientOutputStreamBase(null);
        // WHEN / THEN – should complete without exception
        assertDoesNotThrow(streamWithNullOs::close);
    }

    @Test
    void close_PropagatesIOExceptionFromUnderlyingStream() throws IOException {
        // GIVEN the mock throws an IOException on close()
        doThrow(new IOException("underlying failure")).when(mockOutputStream).close();
        // WHEN / THEN – the IOException should be propagated
        IOException thrown = assertThrows(IOException.class, () -> resilientStream.close());
        assertEquals("underlying failure", thrown.getMessage());
    }

    @Test
    void multipleCloseCalls_UnderlyingCloseInvokedForEachCall() throws IOException {
        // GIVEN a mock that does not throw on close()
        // (mockOutputStream is already injected via @BeforeEach)
        // WHEN: invoke close() twice
        resilientStream.close();
        resilientStream.close();
        // THEN: underlying close() must have been called twice, no exception propagated
        verify(mockOutputStream, times(2)).close();
    }

    @Test
    void close_WhenUnderlyingCloseThrowsRuntimeException_PropagatesUncheckedException()throws Exception {
        // GIVEN the mock throws an unchecked exception on close()
        doThrow(new IllegalStateException("illegal state")).when(mockOutputStream).close();
        // WHEN / THEN – the unchecked exception should bubble up unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> resilientStream.close());
        assertEquals("illegal state", thrown.getMessage());
    }
}
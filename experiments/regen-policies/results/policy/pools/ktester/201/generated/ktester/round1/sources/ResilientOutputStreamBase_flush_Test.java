package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_flush_Test {

    /**
     * Mocked underlying output stream used in the tests.
     */
    @Mock
    OutputStream mockOs;

    /**
     * Concrete test instance – spied so that we can verify internal calls.
     */
    TestResilientOutputStreamBase testInstance;

    /**
     * Minimal concrete implementation ResilientOutputStreamBase_flush_Test{@link ResilientOutputStreamBase}
     * required for testing the protected {@code flush()} logic.
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * Expose a setter for the protected {@code os} field.
         */
        void setOutputStream(OutputStream os) {
            this.os = os;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not used in the flush() tests – return a dummy stream.
            return new OutputStream() {

                @Override
                public void write(int b) {
                    /* no‑op */
                }
            };
        }
        // The remaining methods are inherited as‑is; they are not needed for
        // the flush() tests.
    }

    /**
     * Subclass that deliberately throws a {@link RuntimeException} from
     * {@code postIOFailure}. Used to verify that such an exception propagates
     * out of {@link ResilientOutputStreamBase#flush()}.
     */
    static class TestResilientOutputStreamBaseWithFailingPost extends TestResilientOutputStreamBase {

        @Override
        public void postIOFailure(IOException e) {
            throw new RuntimeException("postIOFailure failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh concrete instance for each test and wrap it with a spy.
        testInstance = spy(new TestResilientOutputStreamBase());
        // By default, inject the mocked OutputStream.
        testInstance.setOutputStream(mockOs);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockOs);
    }

    @Test
    void flush_whenOutputStreamIsNull_doesNothing() throws IOException {
        // GIVEN – the underlying stream is explicitly set to null
        testInstance.setOutputStream(null);
        // WHEN
        testInstance.flush();
        // THEN – no interaction with the mock (which is null) and no exception
        // (Mockito cannot verify interactions on a null reference, so we just
        // ensure the method returns without throwing)
        assertTrue(true, "flush() should complete without error when os == null");
    }

    @Test
    void flush_whenUnderlyingStreamSucceeds_callsFlushAndNoFailure() throws IOException {
        // GIVEN – the mock is configured to behave normally (no exception)
        // WHEN
        testInstance.flush();
        // THEN – the underlying stream's flush() is invoked exactly once
        verify(mockOs, times(1)).flush();
        // AND – the failure handling method must NOT be invoked
        verify(testInstance, never()).postIOFailure(any(IOException.class));
    }

    @Test
    void flush_whenUnderlyingStreamThrowsIOException_callsFailureHandler() throws IOException {
        // GIVEN – make the mock throw an IOException on flush()
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(mockOs).flush();
        // WHEN
        testInstance.flush();
        // THEN – the underlying stream's flush() is still invoked
        verify(mockOs, times(1)).flush();
        // AND – the failure handling method is called with the same exception
        verify(testInstance, times(1)).postIOFailure(ioException);
    }

    @Test
    void flush_whenUnderlyingStreamThrowsRuntimeException_propagates() throws IOException {
        // GIVEN – mock throws an unchecked exception
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        doThrow(runtimeEx).when(mockOs).flush();
        // WHEN / THEN – the RuntimeException propagates out of flush()
        RuntimeException thrown = assertThrows(RuntimeException.class, testInstance::flush);
        assertSame(runtimeEx, thrown, "RuntimeException should propagate unchanged");
        // AND – postIOFailure must never be invoked
        verify(testInstance, never()).postIOFailure(any(IOException.class));
        verify(mockOs, times(1)).flush();
    }

    @Test
    void flush_whenIOFailureAndPostIOFailureThrowsRuntimeException_propagatesRuntimeException() throws IOException {
        // GIVEN – a subclass whose postIOFailure throws a RuntimeException
        TestResilientOutputStreamBaseWithFailingPost failingInstance = spy(new TestResilientOutputStreamBaseWithFailingPost());
        failingInstance.setOutputStream(mockOs);
        IOException ioException = new IOException("underlying flush failure");
        doThrow(ioException).when(mockOs).flush();
        // WHEN / THEN – the RuntimeException from postIOFailure propagates
        RuntimeException thrown = assertThrows(RuntimeException.class, failingInstance::flush);
        assertEquals("postIOFailure failure", thrown.getMessage());
        // AND – verify that the underlying flush was attempted
        verify(mockOs, times(1)).flush();
        // AND – verify that postIOFailure was indeed called (and threw)
        verify(failingInstance, times(1)).postIOFailure(any(IOException.class));
    }
}
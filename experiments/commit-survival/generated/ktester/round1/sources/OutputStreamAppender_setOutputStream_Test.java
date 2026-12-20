package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.encoder.Encoder;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setOutputStream_Test {

    // the real instance under test
    OutputStreamAppender<Object> realAppender;

    // mock encoder supplied by the test
    @Mock
    Encoder<Object> mockEncoder;

    // previous stream that must be closed
    @Mock
    OutputStream mockOldStream;

    // the stream passed to setOutputStream
    @Mock
    OutputStream mockNewStream;

    @BeforeEach
    void setupBeforeEach() {
        realAppender = new OutputStreamAppender<>();
        // By default the appender has no encoder – individual tests will set it as needed
        // The Context is not required for the behaviour we are testing
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that any background resources are released
        realAppender.stop();
    }

    private static Stream<Arguments> encoderNullPathProvider() {
        return Stream.of(Arguments.of(new ByteArrayOutputStream()), Arguments.of((OutputStream) null));
    }

    private static Stream<Arguments> closeOutputStreamExceptionProvider() {
        return Stream.of(Arguments.of(new ByteArrayOutputStream()), Arguments.of((OutputStream) null));
    }

    @Test
    void setOutputStream_closesPreviousStream_andStoresNewOne() throws Exception {
        // Arrange: first associate an old stream with the appender
        realAppender.setOutputStream(mockOldStream);
        // Spy on the appender to be able to verify protected method calls
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Act: set a new stream
        spyAppender.setOutputStream(mockNewStream);
        // Assert: the old stream must have been closed
        verify(mockOldStream, times(1)).close();
        // The new stream must be stored
        assertSame(mockNewStream, spyAppender.getOutputStream(), "The outputStream field should reference the newly supplied stream");
        // The lock must be released after the call
        assertFalse(spyAppender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after setOutputStream completes");
    }

    @Test
    void setOutputStream_withEncoder_initialisesEncoder() throws Exception {
        // Arrange
        realAppender.setEncoder(mockEncoder);
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Act
        spyAppender.setOutputStream(mockNewStream);
        // Assert: encoderInit() should be invoked exactly once
        verify(spyAppender, times(1)).encoderInit();
        // No warning should be emitted
        verify(spyAppender, never()).addWarn(anyString());
        // The stream must be stored
        assertSame(mockNewStream, spyAppender.getOutputStream());
        // Lock released
        assertFalse(spyAppender.streamWriteLock.isLocked());
    }

    @Test
    void setOutputStream_withoutEncoder_addsWarningAndDoesNotInitEncoder() throws Exception {
        // Arrange: explicitly set encoder to null
        realAppender.setEncoder(null);
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Act
        spyAppender.setOutputStream(mockNewStream);
        // Assert: a warning containing the expected text must be added
        verify(spyAppender, times(1)).addWarn(contains("Encoder has not been set"));
        // encoderInit must NOT be called
        verify(spyAppender, never()).encoderInit();
        // The stream is still stored (the method stores it before returning)
        assertSame(mockNewStream, spyAppender.getOutputStream());
        // Lock released
        assertFalse(spyAppender.streamWriteLock.isLocked());
    }

    @Test
    void setOutputStream_isThreadSafe_lockIsAlwaysReleasedEvenOnException() throws Exception {
        // Arrange: make the old stream throw an IOException on close to simulate failure
        doThrow(new RuntimeException("close failed")).when(mockOldStream).close();
        realAppender.setOutputStream(mockOldStream);
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Act & Assert: the exception propagates but the lock is still released
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.setOutputStream(mockNewStream), "Expected exception from closing the previous stream");
        assertEquals("close failed", thrown.getMessage());
        // Verify that despite the exception the lock is not held
        assertFalse(spyAppender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked even when an exception occurs");
    }

    /**
     * Encoder‑null path – verifies that a warning is logged, the encoder is not
     * initialised and the supplied stream (including {@code null}) is stored.
     */
    @ParameterizedTest(name = "[{index}] outputStream = {0}")
    @MethodSource("encoderNullPathProvider")
    void setOutputStream_encoderNullPath(OutputStream newStream) throws Exception {
        // Arrange: ensure encoder is null (default state) and spy the appender
        realAppender.setEncoder(null);
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Act
        spyAppender.setOutputStream(newStream);
        // Assert: a warning about missing encoder is added
        verify(spyAppender, times(1)).addWarn(contains("Encoder has not been set"));
        // Encoder initialisation must not happen
        verify(spyAppender, never()).encoderInit();
        // The supplied stream (or null) must be stored
        assertSame(newStream, spyAppender.getOutputStream(), "The outputStream field should reference the supplied stream (or null)");
        // The lock must be released after the method returns
        assertFalse(spyAppender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after setOutputStream completes");
    }

    /**
     * closeOutputStream exception path – forces {@code closeOutputStream()} to
     * throw a {@link RuntimeException}. The exception must propagate and the
     * internal lock must be released, regardless of whether the new stream is
     * {@code null} or non‑null.
     */
    @ParameterizedTest(name = "[{index}] new outputStream = {0}")
    @MethodSource("closeOutputStreamExceptionProvider")
    void setOutputStream_closeOutputStreamException(OutputStream newStream) throws Exception {
        // Arrange:
        // 1. Configure an encoder (required for the normal flow after close)
        realAppender.setEncoder(mockEncoder);
        // 2. Associate an old stream so that closeOutputStream() will be invoked
        realAppender.setOutputStream(mockOldStream);
        // 3. Spy the appender and stub closeOutputStream() to throw
        OutputStreamAppender<Object> spyAppender = Mockito.spy(realAppender);
        doThrow(new RuntimeException("closeOutputStream failed")).when(spyAppender).closeOutputStream();
        // Act & Assert: the exception propagates
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.setOutputStream(newStream), "Expected RuntimeException from closeOutputStream");
        assertEquals("closeOutputStream failed", thrown.getMessage());
        // The lock must be released even when the exception occurs
        assertFalse(spyAppender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after exception");
        // Because the exception occurs before the assignment, the outputStream
        // should remain the previously set stream (mockOldStream)
        assertSame(mockOldStream, spyAppender.getOutputStream(), "outputStream should remain unchanged when closeOutputStream throws");
        // Encoder initialisation must not be called due to early exit
        verify(spyAppender, never()).encoderInit();
    }
}
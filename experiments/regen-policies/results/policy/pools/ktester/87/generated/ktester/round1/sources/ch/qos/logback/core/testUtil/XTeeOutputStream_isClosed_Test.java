package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_isClosed_Test {

    @Mock
    PrintStream // mock used as the target PrintStream
    mockPrintStream;

    XTeeOutputStream xteeOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        xteeOutputStream = new XTeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test to avoid resource leaks
        try {
            xteeOutputStream.close();
        } catch (IOException ignored) {
            // Ignored – the purpose of the test is not to verify close() behavior here
        }
        xteeOutputStream = null;
    }

    /**
     * Sets the private {@code closed} field of the supplied {@link XTeeOutputStream}
     * instance via reflection.
     *
     * @param stream the instance whose field should be modified
     * @param value  the boolean value to set
     */
    private static void setClosedFlagViaReflection(XTeeOutputStream stream, boolean value) {
        try {
            Field closedField = XTeeOutputStream.class.getDeclaredField("closed");
            closedField.setAccessible(true);
            closedField.setBoolean(stream, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set closed flag via reflection", e);
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> initialStateProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(false, false), org.junit.jupiter.params.provider.Arguments.of(true, true));
    }

    @Test
    void isClosed_ShouldReturnFalse_WhenStreamJustCreated() {
        // given – a newly created XTeeOutputStream (handled in @BeforeEach)
        // when
        boolean result = xteeOutputStream.isClosed();
        // then
        assertFalse(result, "A newly created XTeeOutputStream must report not closed");
    }

    @Test
    void isClosed_ShouldReturnTrue_AfterCloseIsInvoked() throws IOException {
        // given – a newly created XTeeOutputStream (handled in @BeforeEach)
        // when
        // close the stream
        xteeOutputStream.close();
        boolean result = xteeOutputStream.isClosed();
        // then
        assertTrue(result, "After close() is called, XTeeOutputStream must report closed");
    }

    @Test
    void isClosed_ShouldReturnFalse_AfterReflectionSetsClosedFalse() {
        // given – force the private field to false via reflection
        setClosedFlagViaReflection(xteeOutputStream, false);
        // when
        boolean result = xteeOutputStream.isClosed();
        // then
        assertFalse(result, "After reflection sets closed to false, isClosed() must return false");
    }

    @Test
    void isClosed_ShouldRemainTrue_AfterMultipleCloseCalls() throws IOException {
        // when – call close twice
        xteeOutputStream.close();
        // second invocation should be harmless
        xteeOutputStream.close();
        // then
        assertTrue(xteeOutputStream.isClosed(), "Calling close() multiple times must leave the closed flag true");
    }

    @Test
    void isClosed_ShouldReturnTrue_WhenClosedFlagForcedTrueBeforeClose() throws IOException {
        // given – set the flag to true via reflection before invoking close()
        setClosedFlagViaReflection(xteeOutputStream, true);
        // when
        xteeOutputStream.close();
        // then
        assertTrue(xteeOutputStream.isClosed(), "If the closed flag is already true, close() must keep it true");
    }

    @Test
    void isClosed_ShouldRemainFalse_AfterWriteOperation() throws IOException {
        // when – write a single byte (the write method is inherited from TeeOutputStream)
        // ASCII 'A'
        xteeOutputStream.write(0x41);
        // then
        assertFalse(xteeOutputStream.isClosed(), "Writing data must not change the closed state");
        // verify that the underlying PrintStream received the write call
        verify(mockPrintStream, times(1)).write(0x41);
    }

    @Test
    void isClosed_ShouldBeTrue_EvenIfUnderlyingCloseThrowsIOException() throws IOException {
        // given – make the mock PrintStream throw IOException on close()
        // Use lenient stubbing to avoid UnnecessaryStubbingException if the implementation
        // does not invoke close() on the underlying PrintStream.
        lenient().doThrow(new IOException("mocked IO error")).when(mockPrintStream).close();
        // when – close the XTeeOutputStream; we expect the exception to propagate
        // (the implementation may swallow it, but we guard with try/catch anyway)
        try {
            xteeOutputStream.close();
        } catch (IOException ignored) {
            // The test focuses on the closed flag, not on exception handling.
        }
        // then – the flag must be true regardless of the exception
        assertTrue(xteeOutputStream.isClosed(), "Even if underlying close() throws, XTeeOutputStream must report closed");
    }

    /**
     * Demonstrates a parameterized approach for the “initial state” group.
     * Not strictly required for the current JSON, but kept as an illustration.
     */
    @ParameterizedTest(name = "{index} => forcedClosed={0}, expected={1}")
    @MethodSource("initialStateProvider")
    void isClosed_ParameterizedInitialState(boolean forcedClosed, boolean expected) {
        // given – optionally force the internal flag via reflection
        setClosedFlagViaReflection(xteeOutputStream, forcedClosed);
        // when
        boolean result = xteeOutputStream.isClosed();
        // then
        assertEquals(expected, result, () -> "When forcedClosed=" + forcedClosed + " isClosed() should return " + expected);
    }
}

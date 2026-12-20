package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getPrintStream_Test {

    /**
     * Instance under test.
     */
    private OnFileStatusListener listener;

    /**
     * Mocked PrintStream that will be injected into the listener.
     */
    @Mock
    private PrintStream mockPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test.
        // Do NOT inject the mock here; each test decides whether it needs injection.
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test leakage.
        listener = null;
    }

    @Test
    void getPrintStream_returnsInjectedPrintStream() {
        // Directly assign the mock (field is package‑private).
        listener.ps = mockPrintStream;
        // When
        PrintStream returned = listener.getPrintStream();
        // Then
        assertSame(mockPrintStream, returned, "getPrintStream() should return the PrintStream that was set on the listener");
    }

    @Test
    @DisplayName("Initially, getPrintStream() returns null")
    void getPrintStream_initiallyNull() {
        // No injection performed.
        PrintStream result = listener.getPrintStream();
        assertNull(result, "A newly constructed listener should return null from getPrintStream()");
    }

    @Test
    @DisplayName("Direct injection of a mock PrintStream returns the same mock")
    void getPrintStream_directMockInjection() {
        // Directly assign the mock (field is package‑private).
        listener.ps = mockPrintStream;
        PrintStream result = listener.getPrintStream();
        assertSame(mockPrintStream, result, "getPrintStream() should return the mock PrintStream that was directly assigned");
    }

    @Test
    @DisplayName("Reflection injection of a real PrintStream (ByteArrayOutputStream) returns the same instance")
    void getPrintStream_reflectionRealPrintStream() throws Exception {
        // Create a real PrintStream wrapping a ByteArrayOutputStream.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realPs = new PrintStream(baos);
        // Inject via reflection.
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, realPs);
        PrintStream result = listener.getPrintStream();
        assertSame(realPs, result, "getPrintStream() must return the exact PrintStream instance injected via reflection");
    }

    @Test
    @DisplayName("Reflection injection of a mock PrintStream returns the mock")
    void getPrintStream_reflectionMockPrintStream() throws Exception {
        // Inject the Mockito mock via reflection.
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, mockPrintStream);
        PrintStream result = listener.getPrintStream();
        assertSame(mockPrintStream, result, "When a mock PrintStream is injected via reflection, getPrintStream() should return that mock");
    }

    @Test
    @DisplayName("Resetting ps to null after a non‑null value yields null")
    void getPrintStream_resetToNull() throws Exception {
        // Step 1: set a non‑null PrintStream.
        PrintStream tmpPs = new PrintStream(new ByteArrayOutputStream());
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, tmpPs);
        assertNotNull(listener.getPrintStream(), "Precondition: ps should be non‑null after first injection");
        // Step 2: reset the field to null.
        psField.set(listener, null);
        // Verify that getPrintStream() now returns null.
        assertNull(listener.getPrintStream(), "After resetting ps to null, getPrintStream() must return null");
    }
}

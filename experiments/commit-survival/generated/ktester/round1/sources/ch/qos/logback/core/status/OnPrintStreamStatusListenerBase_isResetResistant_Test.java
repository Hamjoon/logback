package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_isResetResistant_Test {

    /**
     * Mocked PrintStream required by the abstract method {@code getPrintStream()}.
     */
    @Mock
    PrintStream mockPrintStream;

    /**
     * Concrete instance of the abstract class under test.
     */
    private OnPrintStreamStatusListenerBase listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        listener = new OnPrintStreamStatusListenerBase() {

            @Override
            protected PrintStream getPrintStream() {
                // Return the Mockito‑mocked PrintStream.
                return mockPrintStream;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the listener reference to help GC; no other cleanup needed.
        listener = null;
    }

    @Test
    @DisplayName("Default resetResistant flag should be false")
    void defaultIsResetResistant() {
        // given – listener created in @BeforeEach
        // when
        boolean result = listener.isResetResistant();
        // then
        assertFalse(result, "resetResistant should be false by default");
    }

    @Test
    @DisplayName("Setter should affect isResetResistant()")
    void setResetResistantChangesFlag() {
        // given
        listener.setResetResistant(true);
        // when
        boolean result = listener.isResetResistant();
        // then
        assertTrue(result, "resetResistant should reflect the value set via setResetResistant(true)");
    }

    @Test
    @DisplayName("Setting resetResistant back to false works")
    void resetResistantCanBeCleared() {
        // given – set to true first
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant(), "pre‑condition: flag should be true after setting true");
        // when – clear the flag
        listener.setResetResistant(false);
        // then
        assertFalse(listener.isResetResistant(), "resetResistant should be false after setting false");
    }
}

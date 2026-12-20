package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getEventPlayer_Test {

    // Mocks for the dependencies required by the constructor
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // Instance under test
    SaxEventInterpreter interpreter;

    // A fresh interpreter is created before each test
    @BeforeEach
    void setupBeforeEach() {
        // ElementPath can be a real instance – it has no side‑effects for this test
        ElementPath initialElementPath = new ElementPath();
        // The list of SaxEvents can be empty; the EventPlayer will still be created
        List<SaxEvent> emptyEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    @AfterEach
    void teardownAfterEach() {
        // No explicit cleanup required for this test class
        interpreter = null;
    }

    /**
     * Helper that uses reflection to set the package‑private {@code eventPlayer}
     * field on the interpreter instance.
     *
     * @param value the {@link EventPlayer} (or {@code null}) to inject
     */
    private void injectEventPlayer(EventPlayer value) {
        try {
            Field field = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
            field.setAccessible(true);
            field.set(interpreter, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inject EventPlayer via reflection", e);
        }
    }

    @Test
    @DisplayName("getEventPlayer() should return the EventPlayer instance created by the constructor")
    void testGetEventPlayerReturnsInitializedInstance() {
        // When
        EventPlayer player = interpreter.getEventPlayer();
        // Then
        assertNotNull(player, "EventPlayer should have been initialized in the constructor");
        // Verify that repeated calls return the same reference
        assertSame(player, interpreter.getEventPlayer(), "Subsequent calls to getEventPlayer() must return the same instance");
    }

    @Test
    @DisplayName("EventPlayer instance should be associated with the interpreter passed to its constructor")
    void testEventPlayerHasCorrectInterpreterReference() {
        // When
        EventPlayer player = interpreter.getEventPlayer();
        // Then
        // The EventPlayer class has a package‑private field that stores the interpreter.
        // Since we must not access private members directly, we rely on its public behaviour:
        // calling play() on the player should not throw a NullPointerException because the
        // interpreter reference inside EventPlayer is correctly set.
        // (The actual play logic is not exercised here; we only ensure the object is usable.)
        assertDoesNotThrow(player::play, "EventPlayer.play() should be callable without NPE");
    }

    @Test
    @DisplayName("When no EventPlayer is assigned, getEventPlayer() should return null")
    void testGetEventPlayerReturnsNullWhenUninitialized() {
        // Arrange: explicitly clear the field that the constructor may have set
        injectEventPlayer(null);
        // Act
        EventPlayer result = interpreter.getEventPlayer();
        // Assert
        assertNull(result, "Expected getEventPlayer() to return null when the internal field is not set");
    }

    @Test
    @DisplayName("After assigning a non‑null EventPlayer, getEventPlayer() returns the same instance")
    void testGetEventPlayerReturnsAssignedInstance() {
        // Arrange: create a mock EventPlayer and inject it
        EventPlayer mockPlayer = mock(EventPlayer.class);
        injectEventPlayer(mockPlayer);
        // Act
        EventPlayer result = interpreter.getEventPlayer();
        // Assert
        assertNotNull(result, "The getter should not return null after a non‑null instance is injected");
        assertSame(mockPlayer, result, "getEventPlayer() must return the exact EventPlayer instance that was injected");
    }
}

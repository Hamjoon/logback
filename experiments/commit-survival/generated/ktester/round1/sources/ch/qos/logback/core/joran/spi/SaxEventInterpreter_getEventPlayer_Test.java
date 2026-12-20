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

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getEventPlayer_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // ----- objects under test ---------------------------------------------
    SaxEventInterpreter interpreter;

    // ----- test data -------------------------------------------------------
    ElementPath elementPath;

    List<SaxEvent> saxEvents;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a simple, real ElementPath (empty path is fine for the test)
        elementPath = new ElementPath();
        // Use an empty list of SaxEvent – the EventPlayer can handle it.
        saxEvents = new ArrayList<>();
        // Create the interpreter with mocked Context and RuleStore.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents);
    }

    @Test
    @DisplayName("getEventPlayer() should return a non‑null EventPlayer instance")
    void getEventPlayer_returnsNonNull() {
        EventPlayer player = interpreter.getEventPlayer();
        assertNotNull(player, "EventPlayer should not be null after construction");
    }

    @Test
    @DisplayName("getEventPlayer() should consistently return the same instance")
    void getEventPlayer_returnsSameInstance() {
        EventPlayer firstCall = interpreter.getEventPlayer();
        EventPlayer secondCall = interpreter.getEventPlayer();
        assertSame(firstCall, secondCall, "Multiple invocations must return the same EventPlayer object");
    }

    /**
     * Default behaviour – the {@code eventPlayer} field is never set by the constructor,
     * therefore the getter should return {@code null}.
     */
    @Test
    @DisplayName("Default behavior: getEventPlayer() returns null when not initialised")
    void getEventPlayer_returnsNullByDefault() {
        EventPlayer player = interpreter.getEventPlayer();
        assertNull(player, "EventPlayer should be null for a freshly created interpreter");
    }

    /**
     * After manually injecting a concrete {@link EventPlayer} implementation,
     * the getter must return the exact same instance.
     */
    @Test
    @DisplayName("After setting EventPlayer via reflection, getter returns the same instance")
    void getEventPlayer_returnsInjectedInstance() throws Exception {
        // create a mock EventPlayer (could also be a real subclass if needed)
        EventPlayer mockPlayer = org.mockito.Mockito.mock(EventPlayer.class);
        // inject the mock into the private field
        Field field = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
        field.setAccessible(true);
        field.set(interpreter, mockPlayer);
        // verify that the getter returns the injected instance
        EventPlayer returned = interpreter.getEventPlayer();
        assertSame(mockPlayer, returned, "Getter must return the exact EventPlayer instance that was injected");
    }

    /**
     * Verify that resetting the private {@code eventPlayer} field back to {@code null}
     * makes the getter return {@code null} again.
     */
    @Test
    @DisplayName("Setting EventPlayer back to null results in getter returning null")
    void getEventPlayer_returnsNullAfterReset() throws Exception {
        // Step 1 – inject a mock instance
        EventPlayer mockPlayer = org.mockito.Mockito.mock(EventPlayer.class);
        Field field = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
        field.setAccessible(true);
        field.set(interpreter, mockPlayer);
        assertNotNull(interpreter.getEventPlayer(), "Pre‑condition: getter should return the injected mock");
        // Step 2 – reset the field to null
        field.set(interpreter, null);
        // Step 3 – verify getter now returns null
        assertNull(interpreter.getEventPlayer(), "After resetting the field to null, getter must return null");
    }

    /**
     * Default behaviour – the {@code eventPlayer} field is set by the constructor,
     * therefore the getter should return a non‑null instance.
     */
    @Test
    @DisplayName("Default behavior: getEventPlayer() returns a non‑null instance after construction")
    void getEventPlayer_returnsNonNullByDefault() {
        EventPlayer player = interpreter.getEventPlayer();
        assertNotNull(player, "EventPlayer should be non‑null for a freshly created interpreter");
    }
}

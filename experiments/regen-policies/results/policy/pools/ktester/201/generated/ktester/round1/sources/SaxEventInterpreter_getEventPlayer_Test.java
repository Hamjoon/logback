package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getEventPlayer_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockInitialElementPath;

    // -----------------------------------------------------------------------
    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // An empty list of SaxEvent is sufficient – the EventPlayer does not
        // need any events for the purpose of these tests.
        List<SaxEvent> emptyEventList = new ArrayList<>();
        // Create the interpreter with mocked collaborators.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockInitialElementPath, emptyEventList);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    // -----------------------------------------------------------------------
    private void setEventPlayerField(EventPlayer value) throws Exception {
        Field field = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
        field.setAccessible(true);
        field.set(interpreter, value);
    }

    // -----------------------------------------------------------------------
    static Stream<EventPlayer> eventPlayerProvider() {
        // Only a Mockito mock is needed – creating a real EventPlayer requires
        // a SaxEventInterpreter and a list of SaxEvent, which are not readily
        // available in this static context.
        return Stream.of(mock(EventPlayer.class));
    }

    @Test
    void getEventPlayer_returnsNonNullAndSameInstance() {
        // GIVEN – the interpreter has been created in @BeforeEach
        // WHEN – we trigger lazy creation by calling startDocument()
        interpreter.startDocument();
        EventPlayer firstCall = interpreter.getEventPlayer();
        EventPlayer secondCall = interpreter.getEventPlayer();
        // THEN – the instance must be non‑null and identical
        assertNotNull(firstCall, "EventPlayer should be initialised after startDocument()");
        assertSame(firstCall, secondCall, "Subsequent calls to getEventPlayer() must return the same instance");
    }

    /**
     * Group: initialState
     *
     * <p>When a new {@link SaxEventInterpreter} is instantiated, the internal
     * {@code eventPlayer} field is never initialised, so {@code getEventPlayer()}
     * should return {@code null}.</p>
     */
    @Test
    void getEventPlayer_initiallyReturnsNull() {
        // WHEN
        EventPlayer result = interpreter.getEventPlayer();
        // THEN
        assertNull(result, "EventPlayer should be null immediately after construction");
    }

    @ParameterizedTest(name = "[{index}] setEventPlayerViaReflection with instance: {0}")
    @MethodSource("eventPlayerProvider")
    void getEventPlayer_returnsInjectedInstance(EventPlayer injected) throws Exception {
        // GIVEN – inject a mock EventPlayer via reflection
        setEventPlayerField(injected);
        // WHEN
        EventPlayer result = interpreter.getEventPlayer();
        // THEN
        assertSame(injected, result, "Getter must return the exact EventPlayer instance that was injected");
    }

    // -----------------------------------------------------------------------
    @Test
    void getEventPlayer_multipleCallsReturnSameInstance() throws Exception {
        // GIVEN – inject a mock EventPlayer
        EventPlayer injected = mock(EventPlayer.class);
        setEventPlayerField(injected);
        // WHEN – call the getter several times
        EventPlayer first = interpreter.getEventPlayer();
        EventPlayer second = interpreter.getEventPlayer();
        EventPlayer third = interpreter.getEventPlayer();
        // THEN – all references must be identical
        assertSame(injected, first, "First call should return the injected instance");
        assertSame(first, second, "Second call should return the same instance as first");
        assertSame(second, third, "Third call should return the same instance as previous calls");
    }

    // -----------------------------------------------------------------------
    @Test
    void getEventPlayer_becomesNonNullAfterStartDocument() {
        // GIVEN – initially the field is null
        assertNull(interpreter.getEventPlayer(), "Pre‑condition: EventPlayer must be null before startDocument()");
        // WHEN – invoke a public method that lazily creates the EventPlayer
        interpreter.startDocument();
        // THEN – the getter should now return a non‑null instance
        EventPlayer after = interpreter.getEventPlayer();
        assertNotNull(after, "EventPlayer should be non‑null after startDocument()");
    }
}

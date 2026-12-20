package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startDocument_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // ----- object under test ------------------------------------------------
    SaxEventInterpreter interpreter;

    // ----- test data --------------------------------------------------------
    ElementPath elementPath;

    List<SaxEvent> emptySaxEvents;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh, minimal element path and an empty list of events.
        // starts with an empty path
        elementPath = new ElementPath();
        // no pre‑recorded events
        emptySaxEvents = new ArrayList<>();
        // Create the interpreter with mocked Context and RuleStore.
        // The constructor signature used here matches the one employed by
        // Logback's test suite (Context, RuleStore, ElementPath, List<SaxEvent>).
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, emptySaxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test does not interact with the mocks.
        // This also guards against accidental side‑effects in future implementations.
        verifyNoInteractions(mockContext, mockRuleStore);
    }

    @Test
    void startDocument_ShouldDoNothingAndLeaveStateIntact() {
        // GIVEN – the interpreter is freshly created (handled in @BeforeEach)
        // WHEN – the startDocument callback is invoked
        assertDoesNotThrow(() -> interpreter.startDocument(), "startDocument should never throw an exception");
        // THEN – the observable state must remain unchanged
        // 1. Locator is never set by startDocument, therefore it should be null.
        assertNull(interpreter.getLocator(), "Locator should remain null after startDocument");
        // 2. EventPlayer is created in the constructor and must be non‑null.
        assertNotNull(interpreter.getEventPlayer(), "EventPlayer should be initialised by the constructor");
        // 3. The element path returned by the interpreter should be a copy of the
        //    one supplied at construction time.
        assertEquals(elementPath, interpreter.getCopyOfElementPath(), "ElementPath copy should match the initial path");
    }
}
package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.xml.sax.Attributes;
import java.lang.reflect.Field;
import java.util.Stack;
import ch.qos.logback.core.joran.action.Action;
import org.xml.sax.Locator;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startDocument_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // ElementPath has a public no‑arg constructor, no need to mock it
    ElementPath initialElementPath;

    List<SaxEvent> emptyEventList;

    // Instance under test
    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh, minimal environment for each test
        // empty path
        initialElementPath = new ElementPath();
        // no pre‑recorded events
        emptyEventList = new ArrayList<>();
        // Build the interpreter with the mocked collaborators
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the test did not accidentally trigger any interaction
        // with the mocked collaborators that the empty implementation should not
        // cause. This also guards against future regressions if the method
        // acquires behaviour.
        verifyNoInteractions(mockContext, mockRuleStore);
    }

    /**
     * Retrieves the value of a private field using reflection.
     *
     * @param target    the object from which the field is read
     * @param fieldName the exact name of the field
     * @return the field value (may be {@code null})
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access private field '" + fieldName + "': " + e.getMessage());
            // unreachable
            return null;
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void startDocument_ShouldExecuteWithoutExceptionAndLeaveStateUntouched() {
        // Given – the interpreter is already constructed in @BeforeEach
        // When – the method under test is invoked
        assertDoesNotThrow(() -> interpreter.startDocument());
        // Then – internal fields that are observable through public getters
        // must retain their original values.
        assertNull(interpreter.getLocator(), "Locator should remain null after startDocument");
        assertNotNull(interpreter.getEventPlayer(), "EventPlayer should have been created by the constructor");
        assertEquals(initialElementPath, interpreter.getCopyOfElementPath(), "ElementPath should stay unchanged after startDocument");
    }

    @Test
    @DisplayName("startDocument – single call leaves all internal fields unchanged")
    void startDocument_NoStateChange_SingleCall() throws Exception {
        // Capture the initial state via public getters and reflection
        Locator beforeLocator = interpreter.getLocator();
        EventPlayer beforeEventPlayer = interpreter.getEventPlayer();
        // direct field access via reflection
        Context beforeContext = interpreter.context;
        Stack<Action> beforeActionStack = (Stack<Action>) getPrivateField(interpreter, "actionStack");
        ElementPath beforeSkip = (ElementPath) getPrivateField(interpreter, "skip");
        // -----------------------------------------------------------------
        // When: invoke the method under test
        // -----------------------------------------------------------------
        assertDoesNotThrow(() -> interpreter.startDocument(), "startDocument should not throw any exception");
        // -----------------------------------------------------------------
        // Then: all captured values must be identical after the call
        // -----------------------------------------------------------------
        assertSame(beforeLocator, interpreter.getLocator(), "Locator must remain unchanged after startDocument");
        assertSame(beforeEventPlayer, interpreter.getEventPlayer(), "EventPlayer must remain unchanged after startDocument");
        assertSame(mockContext, interpreter.context, "Context reference must stay the same after startDocument");
        assertSame(beforeActionStack, getPrivateField(interpreter, "actionStack"), "actionStack must remain unchanged after startDocument");
        assertSame(beforeSkip, getPrivateField(interpreter, "skip"), "skip must remain unchanged after startDocument");
    }

    @Test
    @DisplayName("startDocument – multiple calls are idempotent and keep state intact")
    void startDocument_NoStateChange_MultipleCalls() throws Exception {
        // Record the initial snapshot once
        Locator initialLocator = interpreter.getLocator();
        EventPlayer initialEventPlayer = interpreter.getEventPlayer();
        Context initialContext = interpreter.context;
        Stack<Action> initialActionStack = (Stack<Action>) getPrivateField(interpreter, "actionStack");
        ElementPath initialSkip = (ElementPath) getPrivateField(interpreter, "skip");
        // Call startDocument twice consecutively
        assertDoesNotThrow(() -> interpreter.startDocument(), "First invocation of startDocument should not throw");
        assertDoesNotThrow(() -> interpreter.startDocument(), "Second invocation of startDocument should not throw");
        // Verify that none of the fields have changed
        assertSame(initialLocator, interpreter.getLocator(), "Locator must stay unchanged after multiple startDocument calls");
        assertSame(initialEventPlayer, interpreter.getEventPlayer(), "EventPlayer must stay unchanged after multiple startDocument calls");
        assertSame(initialContext, interpreter.context, "Context must stay unchanged after multiple startDocument calls");
        assertSame(initialActionStack, getPrivateField(interpreter, "actionStack"), "actionStack must stay unchanged after multiple startDocument calls");
        assertSame(initialSkip, getPrivateField(interpreter, "skip"), "skip must stay unchanged after multiple startDocument calls");
    }
}
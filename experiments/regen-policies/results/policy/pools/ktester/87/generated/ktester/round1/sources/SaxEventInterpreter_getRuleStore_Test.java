package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getRuleStore_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context // Context is an interface in Logback, so we mock it
    mockContext;

    @Mock
    RuleStore // RuleStore is a concrete class but we mock to avoid any side‑effects
    mockRuleStore;

    // real instance – simple POJO
    private ElementPath elementPath;

    // empty list is sufficient for this test
    private List<SaxEvent> saxEvents;

    // object under test
    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the non‑mock collaborators.
        elementPath = new ElementPath();
        saxEvents = new ArrayList<>();
        // Create the object under test with the mocked dependencies.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
        saxEvents = null;
        elementPath = null;
    }

    // --------------------------------------------------------------------- //
    @Test
    void getRuleStore_returnsSameInstanceProvidedInConstructor() {
        // When
        RuleStore returned = interpreter.getRuleStore();
        // Then
        assertNotNull(returned, "The returned RuleStore should not be null");
        assertSame(mockRuleStore, returned, "SaxEventInterpreter#getRuleStore() must return the exact RuleStore instance supplied to the constructor");
    }

    /**
     * Verify that {@code getRuleStore()} returns {@code null} when the interpreter
     * is constructed with a {@code null} RuleStore.
     *
     * <p>This test creates its own interpreter instance because the shared
     * {@code interpreter} field (initialised in {@code @BeforeEach}) always
     * contains a non‑null RuleStore.
     */
    @Test
    void getRuleStore_returnsNullWhenConstructedWithNull() {
        // Arrange: create an interpreter whose ruleStore is null
        SaxEventInterpreter interpreterWithNullRuleStore = new SaxEventInterpreter(mockContext, null, elementPath, saxEvents);
        // When
        RuleStore returned = interpreterWithNullRuleStore.getRuleStore();
        // Then
        assertNull(returned, "When constructed with null, getRuleStore() must return null");
    }

    /**
     * Verify that repeated calls to {@code getRuleStore()} return the same
     * reference (no new objects are created).
     */
    @Test
    void getRuleStore_multipleCallsReturnSameReference() {
        // When – first call
        RuleStore firstCall = interpreter.getRuleStore();
        // When – second call
        RuleStore secondCall = interpreter.getRuleStore();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations of getRuleStore() must return the identical RuleStore instance");
    }
}
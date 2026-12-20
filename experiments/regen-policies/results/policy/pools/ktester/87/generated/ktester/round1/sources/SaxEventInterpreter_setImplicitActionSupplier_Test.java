package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setImplicitActionSupplier_Test {

    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal, non‑null dependencies required by the constructor
        // concrete Context implementation
        ContextBase context = new ContextBase();
        // a mock that returns null for rule look‑ups
        RuleStore ruleStore = mock(RuleStore.class);
        // starts with an empty path
        ElementPath initialPath = new ElementPath();
        // no pre‑recorded events
        List<SaxEvent> saxEvents = new ArrayList<>();
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    @Test
    void setImplicitActionSupplier_assignsSupplierAndIsUsedWhenNoRuleMatches() {
        // Arrange – a supplier that always returns the same NOPAction instance
        Action nopAction = new NOPAction();
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(nopAction);
        // Act – install the supplier
        interpreter.setImplicitActionSupplier(supplier);
        // Trigger a code path that falls back to the implicit supplier:
        // request an applicable action for a path that has no matching rule
        ElementPath unknownPath = new ElementPath("unknown");
        Attributes mockAttributes = mock(Attributes.class);
        Action obtainedAction = interpreter.getApplicableAction(unknownPath, mockAttributes);
        // Assert – the action returned must be the one supplied by our supplier
        assertSame(nopAction, obtainedAction, "When no rule matches, the interpreter should obtain the Action from the implicit supplier.");
        // Verify that the supplier's get() method was indeed invoked
        verify(supplier, atLeastOnce()).get();
    }

    /**
     * Passing {@code null} to {@code setImplicitActionSupplier} should clear any previously
     * stored supplier. Subsequent calls to {@code getApplicableAction} must therefore return {@code null}.
     */
    @Test
    void setImplicitActionSupplier_nullClearsPreviousSupplier() {
        // First install a valid supplier so that we know there is something to clear
        @SuppressWarnings("unchecked")
        Supplier<Action> firstSupplier = mock(Supplier.class);
        when(firstSupplier.get()).thenReturn(new NOPAction());
        interpreter.setImplicitActionSupplier(firstSupplier);
        // Now clear it
        interpreter.setImplicitActionSupplier(null);
        // Attempt to obtain an action for a path with no rule
        ElementPath path = new ElementPath("any");
        Attributes attrs = mock(Attributes.class);
        Action result = interpreter.getApplicableAction(path, attrs);
        assertNull(result, "After setting a null supplier, getApplicableAction should return null.");
    }

    /**
     * If the supplied {@code Supplier<Action>} returns {@code null}, the interpreter must propagate
     * that {@code null} result without throwing an exception.
     */
    @Test
    void setImplicitActionSupplier_supplierReturnsNullPropagatesNull() {
        // Arrange – supplier that returns null
        @SuppressWarnings("unchecked")
        Supplier<Action> nullReturningSupplier = mock(Supplier.class);
        when(nullReturningSupplier.get()).thenReturn(null);
        interpreter.setImplicitActionSupplier(nullReturningSupplier);
        // Act
        ElementPath path = new ElementPath("noRule");
        Attributes attrs = mock(Attributes.class);
        Action result = interpreter.getApplicableAction(path, attrs);
        // Assert
        assertNull(result, "When the supplier returns null, getApplicableAction should also return null.");
        verify(nullReturningSupplier, atLeastOnce()).get();
    }

    /**
     * Exceptions thrown by the implicit action supplier must not be swallowed;
     * they should propagate to the caller of {@code getApplicableAction}.
     */
    @Test
    void setImplicitActionSupplier_supplierThrowsExceptionIsPropagated() {
        // Arrange – supplier that throws a RuntimeException
        @SuppressWarnings("unchecked")
        Supplier<Action> explodingSupplier = mock(Supplier.class);
        when(explodingSupplier.get()).thenThrow(new RuntimeException("boom"));
        interpreter.setImplicitActionSupplier(explodingSupplier);
        // Act & Assert
        ElementPath path = new ElementPath("trigger");
        Attributes attrs = mock(Attributes.class);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(path, attrs), "Exceptions from the implicit supplier should be propagated.");
        assertEquals("boom", thrown.getMessage());
        verify(explodingSupplier, atLeastOnce()).get();
    }

    /**
     * The most recently set supplier overrides any previous one.
     * This test installs two different suppliers sequentially and verifies that the second
     * supplier is the one consulted by {@code getApplicableAction}.
     */
    @Test
    void setImplicitActionSupplier_multipleCallsOverridePreviousSupplier() {
        // First supplier – returns a NOPAction
        Action nopAction = new NOPAction();
        @SuppressWarnings("unchecked")
        Supplier<Action> firstSupplier = mock(Supplier.class);
        when(firstSupplier.get()).thenReturn(nopAction);
        interpreter.setImplicitActionSupplier(firstSupplier);
        // Verify first supplier is used
        ElementPath path = new ElementPath("test");
        Attributes attrs = mock(Attributes.class);
        Action firstResult = interpreter.getApplicableAction(path, attrs);
        assertSame(nopAction, firstResult, "First supplier should provide the NOPAction.");
        // Second supplier – returns a mock Action
        Action testAction = mock(Action.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> secondSupplier = mock(Supplier.class);
        when(secondSupplier.get()).thenReturn(testAction);
        interpreter.setImplicitActionSupplier(secondSupplier);
        // Verify second supplier is now used
        Action secondResult = interpreter.getApplicableAction(path, attrs);
        assertSame(testAction, secondResult, "After overriding, the second supplier should provide its Action.");
        // Verify interaction counts
        verify(firstSupplier, atLeastOnce()).get();
        verify(secondSupplier, atLeastOnce()).get();
    }
}

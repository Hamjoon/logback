package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getApplicableAction_Test {

    @Mock
    RuleStore ruleStore;

    @Mock
    Context context;

    @Mock
    Action // action returned by RuleStore
    ruleAction;

    @Mock
    Action // fallback implicit action
    implicitAction;

    @Mock
    Attributes // dummy attributes passed to the method
    attributes;

    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Create the interpreter with minimal required arguments.
        // An empty ElementPath and an empty list of SaxEvents are sufficient.
        interpreter = new SaxEventInterpreter(context, ruleStore, new ElementPath(), Collections.emptyList());
        // Provide the implicit action supplier that will be used when the rule store
        // does not match any action.
        interpreter.setImplicitActionSupplier(() -> implicitAction);
    }

    @Test
    void getApplicableAction_whenRuleStoreMatches_returnsRuleAction() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> ruleSupplier = () -> ruleAction;
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        // WHEN
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // THEN
        assertSame(ruleAction, result, "The action returned should be the one supplied by RuleStore");
        verify(ruleAction).setContext(context);
        verifyNoInteractions(implicitAction);
    }

    @Test
    void getApplicableAction_whenRuleStoreDoesNotMatch_returnsImplicitAction() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // no matching rule
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // WHEN
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // THEN
        assertSame(implicitAction, result, "The action returned should be the implicit action");
        verify(implicitAction).setContext(context);
        verifyNoInteractions(ruleAction);
    }

    /* --------------------------------------------------------------
     *  RuleStore supplies a fresh Action on each call
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleStoreSupplierProvidesNewInstanceEachCall() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Action first = mock(Action.class);
        Action second = mock(Action.class);
        Supplier<Action> supplier = mock(Supplier.class);
        // first call -> first, second call -> second
        when(supplier.get()).thenReturn(first, second);
        when(ruleStore.matchActions(elementPath)).thenReturn(supplier);
        // WHEN – first invocation
        Action result1 = interpreter.getApplicableAction(elementPath, attributes);
        // WHEN – second invocation
        Action result2 = interpreter.getApplicableAction(elementPath, attributes);
        // THEN
        assertSame(first, result1);
        assertSame(second, result2);
        verify(first).setContext(context);
        verify(second).setContext(context);
        // supplier must be invoked for each call
        verify(supplier, times(2)).get();
    }

    /* --------------------------------------------------------------
     *  Implicit supplier returns a concrete NOPAction
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_implicitSupplierReturnsNOPAction() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // force fallback
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // use a real NOPAction instance
        NOPAction nop = new NOPAction();
        interpreter.setImplicitActionSupplier(() -> nop);
        // WHEN
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // THEN
        assertSame(nop, result);
        // NOPAction inherits setContext from Action; verify that the context was set
        assertEquals(context, nop.getContext());
    }

    /* --------------------------------------------------------------
     *  Defensive: Supplier returns null (both rule and implicit)
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleStoreSupplierReturnsNull_throwsNPE() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> nullReturningSupplier = () -> null;
        when(ruleStore.matchActions(elementPath)).thenReturn(nullReturningSupplier);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "Calling setContext on a null Action should throw NPE");
    }

    @Test
    void getApplicableAction_implicitSupplierReturnsNull_throwsNPE() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // no rule match
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // implicit supplier returns null
        interpreter.setImplicitActionSupplier(() -> null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "Implicit supplier returning null should cause NPE when setContext is invoked");
    }

    /* --------------------------------------------------------------
     *  Null elementPath – delegate to RuleStore (which we make throw NPE)
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_nullElementPath_propagatesNPEFromRuleStore() {
        // GIVEN
        when(ruleStore.matchActions(null)).thenThrow(new NullPointerException("elementPath is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(null, attributes), "Null elementPath should cause RuleStore to throw NPE");
    }

    /* --------------------------------------------------------------
     *  Null attributes – should have no effect
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_nullAttributes_ignoresAttributes() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> ruleSupplier = () -> ruleAction;
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        // WHEN
        Action result = interpreter.getApplicableAction(elementPath, null);
        // THEN
        assertSame(ruleAction, result);
        verify(ruleAction).setContext(context);
        verifyNoInteractions(implicitAction);
    }

    /* --------------------------------------------------------------
     *  Mis‑configuration: ruleStore is null
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_nullRuleStore_throwsNPE() {
        // GIVEN – interpreter constructed with a null ruleStore
        interpreter = new SaxEventInterpreter(context, null, new ElementPath(), Collections.emptyList());
        interpreter.setImplicitActionSupplier(() -> implicitAction);
        ElementPath elementPath = new ElementPath();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "Dereferencing a null ruleStore must cause NPE");
    }

    /* --------------------------------------------------------------
     *  Implicit supplier itself is null
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_nullImplicitSupplier_throwsNPE() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // force fallback
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // explicit null
        interpreter.setImplicitActionSupplier(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "Calling get() on a null implicitActionSupplier should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Supplier throws RuntimeException (both rule and implicit)
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleSupplierThrowsRuntimeException_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> badSupplier = mock(Supplier.class);
        when(badSupplier.get()).thenThrow(new RuntimeException("boom"));
        when(ruleStore.matchActions(elementPath)).thenReturn(badSupplier);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getApplicableAction_implicitSupplierThrowsRuntimeException_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // no rule match
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        Supplier<Action> badImplicit = mock(Supplier.class);
        when(badImplicit.get()).thenThrow(new RuntimeException("implicit boom"));
        interpreter.setImplicitActionSupplier(badImplicit);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("implicit boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Supplier invocation count – ensure exactly one call per method call
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleSupplierInvokedExactlyOnce() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(ruleAction);
        when(ruleStore.matchActions(elementPath)).thenReturn(supplier);
        // WHEN
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // THEN
        assertSame(ruleAction, result);
        verify(supplier, times(1)).get();
        verify(ruleAction).setContext(context);
    }

    /* --------------------------------------------------------------
     *  RuleStore.matchActions throws RuntimeException / Error
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleStoreThrowsRuntimeException_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        when(ruleStore.matchActions(elementPath)).thenThrow(new RuntimeException("ruleStore failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("ruleStore failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_ruleStoreThrowsError_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        when(ruleStore.matchActions(elementPath)).thenThrow(new AssertionError("assertion error"));
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("assertion error", err.getMessage());
    }

    /* --------------------------------------------------------------
     *  Action.setContext throws RuntimeException / Error (rule & implicit)
     * -------------------------------------------------------------- */
    @Test
    void getApplicableAction_ruleActionSetContextThrowsRuntimeException_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> supplier = () -> ruleAction;
        when(ruleStore.matchActions(elementPath)).thenReturn(supplier);
        doThrow(new RuntimeException("setContext failure")).when(ruleAction).setContext(context);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("setContext failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_ruleActionSetContextThrowsError_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        Supplier<Action> supplier = () -> ruleAction;
        when(ruleStore.matchActions(elementPath)).thenReturn(supplier);
        doThrow(new IllegalStateException("illegal state")).when(ruleAction).setContext(context);
        // WHEN / THEN
        IllegalStateException err = assertThrows(IllegalStateException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("illegal state", err.getMessage());
    }

    @Test
    void getApplicableAction_implicitActionSetContextThrowsRuntimeException_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // force implicit
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        doThrow(new RuntimeException("implicit setContext failure")).when(implicitAction).setContext(context);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("implicit setContext failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_implicitActionSetContextThrowsError_propagates() {
        // GIVEN
        ElementPath elementPath = new ElementPath();
        // force implicit
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        doThrow(new NullPointerException("NPE in implicit")).when(implicitAction).setContext(context);
        // WHEN / THEN
        NullPointerException err = assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("NPE in implicit", err.getMessage());
    }
}
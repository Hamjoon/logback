package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getApplicableAction_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    RuleStore ruleStore;

    @Mock
    Context context;

    @Mock
    Action ruleAction;

    @Mock
    Action implicitAction;

    @Mock
    Supplier<Action> ruleSupplier;

    @Mock
    Supplier<Action> implicitSupplier;

    @Mock
    Attributes attributes;

    // ----- System under test ------------------------------------------------
    SaxEventInterpreter interpreter;

    // empty path is fine for the test
    ElementPath elementPath = new ElementPath();

    @BeforeEach
    void setupBeforeEach() {
        // Create the interpreter with an empty list of SaxEvents
        interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, Collections.emptyList());
        // Register the implicit action supplier that will be used when no rule matches
        interpreter.setImplicitActionSupplier(implicitSupplier);
    }

    @Test
    void getApplicableAction_returnsRuleMatchedAction_andSetsContext() {
        // ----- Given ---------------------------------------------------------
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        when(ruleSupplier.get()).thenReturn(ruleAction);
        // implicit supplier should not be invoked in this scenario – no stubbing needed
        // ----- When ----------------------------------------------------------
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // ----- Then ----------------------------------------------------------
        assertSame(ruleAction, result, "The action returned should be the rule‑matched action");
        verify(ruleAction).setContext(context);
        verifyNoInteractions(implicitAction);
    }

    @Test
    void getApplicableAction_returnsImplicitAction_whenNoRuleMatches_andSetsContext() {
        // ----- Given ---------------------------------------------------------
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        when(implicitSupplier.get()).thenReturn(implicitAction);
        // ----- When ----------------------------------------------------------
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        // ----- Then ----------------------------------------------------------
        assertSame(implicitAction, result, "The action returned should be the implicit action");
        verify(implicitAction).setContext(context);
        // Ensure rule‑matched supplier was never used
        verify(ruleSupplier, never()).get();
    }

    @Test
    void getApplicableAction_nullElementPath_fallsBackToImplicitAction() {
        // Even when elementPath is null we still call ruleStore.matchActions(null)
        when(ruleStore.matchActions(null)).thenReturn(null);
        when(implicitSupplier.get()).thenReturn(implicitAction);
        Action result = interpreter.getApplicableAction(null, attributes);
        assertSame(implicitAction, result);
        verify(implicitAction).setContext(context);
    }

    @Test
    void getApplicableAction_nullAttributes_usesRuleStoreAndImplicitSupplier() {
        // Attributes are irrelevant for the decision logic
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        when(implicitSupplier.get()).thenReturn(implicitAction);
        Action result = interpreter.getApplicableAction(elementPath, null);
        assertSame(implicitAction, result);
        verify(implicitAction).setContext(context);
    }

    @Test
    void getApplicableAction_implicitSupplierReturnsNOPAction_contextIsSet() {
        // The implicit supplier returns a concrete NOPAction instance
        NOPAction nop = new NOPAction();
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        when(implicitSupplier.get()).thenReturn(nop);
        Action result = interpreter.getApplicableAction(elementPath, attributes);
        assertSame(nop, result);
        // NOPAction extends Action, so setContext should have been called
        assertEquals(context, nop.getContext(), "NOPAction should have received the interpreter's context");
    }

    @Test
    void getApplicableAction_nullImplicitSupplier_throwsNPE() {
        // Remove the implicit supplier (set to null)
        interpreter.setImplicitActionSupplier(null);
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "Calling getApplicableAction without an implicit supplier should NPE");
    }

    @Test
    void getApplicableAction_ruleSupplierReturnsNullAction_throwsNPE() {
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        // supplier yields null
        when(ruleSupplier.get()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes), "When the rule supplier returns null, a NPE is expected");
    }

    @Test
    void getApplicableAction_nullRuleStore_throwsNPE() {
        // Build interpreter with a null ruleStore
        interpreter = new SaxEventInterpreter(context, null, elementPath, Collections.emptyList());
        interpreter.setImplicitActionSupplier(implicitSupplier);
        // No need to stub implicitSupplier because the method will NPE before using it
        // The method should attempt to call ruleStore.matchActions and NPE
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
    }

    @Test
    void getApplicableAction_ruleStoreThrowsRuntimeException_propagatesException() {
        when(ruleStore.matchActions(elementPath)).thenThrow(new IllegalStateException("rule store failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("rule store failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_ruleSupplierThrowsRuntimeException_propagatesException() {
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        when(ruleSupplier.get()).thenThrow(new IllegalArgumentException("supplier failure"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("supplier failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_implicitSupplierThrowsRuntimeException_propagatesException() {
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        when(implicitSupplier.get()).thenThrow(new IllegalStateException("implicit failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
        assertEquals("implicit failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_implicitSupplierReturnsNullAction_throwsNPE() {
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // implicit supplier yields null
        when(implicitSupplier.get()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(elementPath, attributes));
    }
}

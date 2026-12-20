package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBDTest {

    @Test
    public void testGetApplicableAction() {
        // Mocks for the first (rule‑matched) branch
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> mockRuleSupplier = mock(Supplier.class);
        Action mockRuleAction = mock(Action.class);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        ElementPath elementPath = mock(ElementPath.class);
        Attributes attributes = mock(Attributes.class);
        when(mockRuleStore.matchActions(elementPath)).thenReturn(mockRuleSupplier);

        // Mocks for the implicit‑action branch (should NOT be used in the first call)
        @SuppressWarnings("unchecked")
        Supplier<Action> mockImplicitSupplier = mock(Supplier.class);
        Action mockImplicitAction = mock(Action.class);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);

        // Build the interpreter with the required constructor arguments
        List<SaxEvent> emptyEventList = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                elementPath,
                emptyEventList
        );
        // The implicit‑action supplier is set via its setter (if present)
        interpreter.setImplicitActionSupplier(mockImplicitSupplier);

        // ---- First call: ruleStore provides a matching action ----
        Action result1 = interpreter.getApplicableAction(elementPath, attributes);
        assertSame("Should return the action supplied by ruleStore", mockRuleAction, result1);
        // The returned action must have its context set
        verify(mockRuleAction, times(1)).setContext(mockContext);
        // Implicit supplier must NOT have been invoked
        verify(mockImplicitSupplier, never()).get();

        // Reset interactions for the second scenario
        reset(mockRuleStore, mockRuleSupplier, mockRuleAction, mockImplicitSupplier, mockImplicitAction);
        when(mockRuleStore.matchActions(elementPath)).thenReturn(null);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);

        // ---- Second call: no rule match, implicit action is used ----
        Action result2 = interpreter.getApplicableAction(elementPath, attributes);
        assertSame("Should return the implicit action when no rule matches", mockImplicitAction, result2);
        // The implicit action must have its context set
        verify(mockImplicitAction, times(1)).setContext(mockContext);
        // Ensure rule‑related mocks were not used
        verify(mockRuleStore, times(1)).matchActions(elementPath);
        verifyNoMoreInteractions(mockRuleStore, mockRuleSupplier, mockRuleAction);
    }
}

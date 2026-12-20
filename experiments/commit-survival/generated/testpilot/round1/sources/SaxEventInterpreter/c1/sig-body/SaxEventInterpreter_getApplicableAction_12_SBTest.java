package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBTest {

    @Test
    public void testGetApplicableAction() {
        // ----- Arrange -------------------------------------------------------
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);

        @SuppressWarnings("unchecked")
        Supplier<Action> mockMatchedSupplier = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> mockImplicitSupplier = mock(Supplier.class);

        Attributes mockAttributes = mock(Attributes.class);
        ElementPath elementPath = new ElementPath();

        // concrete actions that will be returned by the suppliers
        Action matchedAction = new NOPAction();
        Action implicitAction = new NOPAction();

        // configure the suppliers to return the concrete actions
        when(mockMatchedSupplier.get()).thenReturn(matchedAction);
        when(mockImplicitSupplier.get()).thenReturn(implicitAction);

        // first call: ruleStore returns a non‑null supplier (matched action)
        when(mockRuleStore.matchActions(elementPath)).thenReturn(mockMatchedSupplier);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockRuleStore,
                                                                 mockImplicitSupplier,
                                                                 mockContext);

        // ----- Act -----------------------------------------------------------
        Action resultWhenMatched = interpreter.getApplicableAction(elementPath, mockAttributes);

        // ----- Assert --------------------------------------------------------
        assertSame("When a rule matches, the returned Action should be the one supplied by the ruleStore",
                   matchedAction, resultWhenMatched);
        assertEquals("The matched Action must have the interpreter's Context set",
                     mockContext, ((ContextAwareImpl) resultWhenMatched).getContext());

        // second call: ruleStore returns null (no matching rule), implicit action should be used
        when(mockRuleStore.matchActions(elementPath)).thenReturn(null);

        Action resultWhenImplicit = interpreter.getApplicableAction(elementPath, mockAttributes);

        assertSame("When no rule matches, the returned Action should be the implicit Action",
                   implicitAction, resultWhenImplicit);
        assertEquals("The implicit Action must have the interpreter's Context set",
                     mockContext, ((ContextAwareImpl) resultWhenImplicit).getContext());

        // verify interactions
        verify(mockMatchedSupplier, times(1)).get();
        verify(mockImplicitSupplier, times(2)).get(); // once for each scenario
        verify(mockRuleStore, times(2)).matchActions(elementPath);
    }
}

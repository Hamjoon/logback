package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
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

        Attributes mockAttributes = mock(Attributes.class);
        ElementPath elementPath = new ElementPath();

        // concrete action that will be returned by the matched supplier
        Action matchedAction = new NOPAction();

        // configure the supplier to return the concrete action
        when(mockMatchedSupplier.get()).thenReturn(matchedAction);

        // first call: ruleStore returns a non‑null supplier (matched action)
        when(mockRuleStore.matchActions(elementPath)).thenReturn(mockMatchedSupplier);

        // SaxEventInterpreter constructor: Context, RuleStore, ElementPath, List<SaxEvent>
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                elementPath,
                new ArrayList<>()
        );

        // ----- Act -----------------------------------------------------------
        Action resultWhenMatched = interpreter.getApplicableAction(elementPath, mockAttributes);

        // ----- Assert --------------------------------------------------------
        assertSame("When a rule matches, the returned Action should be the one supplied by the ruleStore",
                matchedAction, resultWhenMatched);
        assertEquals("The matched Action must have the interpreter's Context set",
                mockContext, resultWhenMatched.getContext());

        // second call: ruleStore returns null (no matching rule), implicit action should be used
        when(mockRuleStore.matchActions(elementPath)).thenReturn(null);

        Action resultWhenImplicit = interpreter.getApplicableAction(elementPath, mockAttributes);

        assertNotNull("When no rule matches, an implicit Action must be returned", resultWhenImplicit);
        assertTrue("The implicit Action should be a NOPAction (default implicit action)",
                resultWhenImplicit instanceof NOPAction);
        assertEquals("The implicit Action must have the interpreter's Context set",
                mockContext, resultWhenImplicit.getContext());

        // verify interactions
        verify(mockMatchedSupplier, times(1)).get();
        verify(mockRuleStore, times(2)).matchActions(elementPath);
    }
}

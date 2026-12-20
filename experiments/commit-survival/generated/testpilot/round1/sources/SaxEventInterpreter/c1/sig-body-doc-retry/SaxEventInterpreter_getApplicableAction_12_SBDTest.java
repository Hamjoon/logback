package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_getApplicableAction_12_SBDTest {

    @Test
    public void testGetApplicableAction() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock collaborators
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> mockImplicitSupplier = Mockito.mock(Supplier.class);
        Context mockContext = Mockito.mock(Context.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Create the interpreter with the constructor that Logback provides
        // (Context, RuleStore, ElementPath, List<SaxEvent>)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                new ElementPath(),
                Collections.emptyList()
        );

        // The setter for the implicit action supplier exists in recent Logback versions.
        // If it does not, we fall back to reflection.
        try {
            interpreter.setImplicitActionSupplier(mockImplicitSupplier);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
            f.setAccessible(true);
            f.set(interpreter, mockImplicitSupplier);
        }

        // Prepare a concrete ElementPath that will be used for the lookup
        ElementPath pathWithRule = new ElementPath();
        pathWithRule.addElement("configuration");
        pathWithRule.addElement("appender");

        // Action that should be returned when the rule store matches
        NOPAction ruleMatchedAction = new NOPAction();
        Supplier<Action> ruleMatchedSupplier = () -> ruleMatchedAction;

        // Configure the rule store mock to return the supplier for the given path
        Mockito.when(mockRuleStore.matchActions(pathWithRule)).thenReturn(ruleMatchedSupplier);

        // Configure the implicit supplier to return a different action (used later)
        NOPAction implicitAction = new NOPAction();
        Mockito.when(mockImplicitSupplier.get()).thenReturn(implicitAction);

        // ----- Act -----------------------------------------------------------
        Action resultWhenRuleMatches = interpreter.getApplicableAction(pathWithRule, mockAttributes);

        // ----- Assert --------------------------------------------------------
        // The action returned must be the one supplied by the rule store
        assertSame("Returned action should be the rule‑matched action",
                ruleMatchedAction, resultWhenRuleMatches);
        // The interpreter must have set the context on the returned action
        assertSame("Context must be set on the returned action",
                mockContext, ((ContextAwareImpl) resultWhenRuleMatches).getContext());

        // ----- Now test the fallback (no rule match) ------------------------
        ElementPath pathWithoutRule = new ElementPath();
        pathWithoutRule.addElement("configuration");
        pathWithoutRule.addElement("unknown");

        // Rule store returns null for this path
        Mockito.when(mockRuleStore.matchActions(pathWithoutRule)).thenReturn(null);

        Action resultWhenNoRule = interpreter.getApplicableAction(pathWithoutRule, mockAttributes);

        // The action returned must be the implicit one
        assertSame("Returned action should be the implicit action when no rule matches",
                implicitAction, resultWhenNoRule);
        // Context must also be set on the implicit action
        assertSame("Context must be set on the implicit action",
                mockContext, ((ContextAwareImpl) resultWhenNoRule).getContext());

        // Verify interactions
        Mockito.verify(mockRuleStore).matchActions(pathWithRule);
        Mockito.verify(mockRuleStore).matchActions(pathWithoutRule);
        Mockito.verify(mockImplicitSupplier).get(); // called for the fallback case
    }
}

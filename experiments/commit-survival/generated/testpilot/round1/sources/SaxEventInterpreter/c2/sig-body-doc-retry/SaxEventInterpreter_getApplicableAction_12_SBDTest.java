package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_SBDTest {

    @Test
    public void testGetApplicableAction() {
        // ----- Arrange -------------------------------------------------------
        // Mock collaborators
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Attributes attributes = Mockito.mock(Attributes.class);

        // Real context to be injected into actions
        Context context = new ContextBase();

        // Implicit action supplier (used when ruleStore yields no match)
        Supplier<Action> implicitSupplier = () -> new NOPAction();

        // Create interpreter with the required constructor arguments
        List<SaxEvent> eventList = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);
        // Register the implicit action supplier
        interpreter.setImplicitActionSupplier(implicitSupplier);

        // ----- Act & Assert – Branch where a rule matches --------------------
        // Prepare a rule‑specific action and its supplier
        Action ruleAction = new NOPAction();
        Supplier<Action> ruleSupplier = () -> ruleAction;

        // Configure ruleStore to return the ruleSupplier for the given path
        Mockito.when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);

        // Invoke the method under test
        Action resultFromRule = interpreter.getApplicableAction(elementPath, attributes);

        // Verify that the returned action is the one supplied by the rule
        assertSame("Should return the rule‑matched action", ruleAction, resultFromRule);
        // Verify that the interpreter injected its context into the action
        assertSame("Context must be set on the rule‑matched action",
                context, ((ContextAwareBase) resultFromRule).getContext());

        // ----- Act & Assert – Branch where no rule matches (implicit) -------
        // Re‑configure ruleStore to simulate “no match”
        Mockito.when(ruleStore.matchActions(elementPath)).thenReturn(null);

        // Invoke again; this time the implicit action should be used
        Action resultImplicit = interpreter.getApplicableAction(elementPath, attributes);

        // The implicit action must be non‑null and different from the rule action
        assertNotNull("Implicit action must not be null", resultImplicit);
        assertNotSame("Implicit action must be different from the rule action",
                ruleAction, resultImplicit);
        // Context must also be set on the implicit action
        assertSame("Context must be set on the implicit action",
                context, ((ContextAwareBase) resultImplicit).getContext());
    }
}

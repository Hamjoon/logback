package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SimpleRuleStore_matchActions_5_STest {

    @Test
    public void testMatchActions() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a rule store with a (mocked) Context
        // ------------------------------------------------------------
        Context mockContext = mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        // mock Action that will be returned by the rule
        Action mockAction = mock(Action.class);

        // create an ElementSelector that matches the pattern "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // register the rule – the supplier simply returns the mock action
        Supplier<Action> actionSupplier = () -> mockAction;
        ruleStore.addRule(selector, actionSupplier);

        // ------------------------------------------------------------
        // Act – build a matching ElementPath using reflection
        // ------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        Method addElementMethod = ElementPath.class.getMethod("addElement", String.class);
        addElementMethod.invoke(matchingPath, "configuration");
        addElementMethod.invoke(matchingPath, "appender");

        Supplier<Action> matchingSupplier = ruleStore.matchActions(matchingPath);

        // ------------------------------------------------------------
        // Assert – the supplier must be non‑null and return the mock action
        // ------------------------------------------------------------
        assertNotNull("Supplier for a matching path must not be null", matchingSupplier);
        Action returnedAction = matchingSupplier.get();
        assertSame("Returned action must be the one registered for the pattern",
                mockAction, returnedAction);

        // ------------------------------------------------------------
        // Act – build a non‑matching ElementPath (again via reflection)
        // ------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        addElementMethod.invoke(nonMatchingPath, "configuration");
        addElementMethod.invoke(nonMatchingPath, "logger");

        Supplier<Action> nonMatchingSupplier = ruleStore.matchActions(nonMatchingPath);

        // ------------------------------------------------------------
        // Assert – the supplier must be null for a path that does not match any rule
        // ------------------------------------------------------------
        assertNull("Supplier for a non‑matching path must be null", nonMatchingSupplier);
    }
}

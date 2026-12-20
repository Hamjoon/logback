package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link SimpleRuleStore#addRule(ElementSelector, String)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code SimpleRuleStore} constructor now requires a {@link Context} argument.</li>
 *   <li>{@code InterpretationContext} is not available in the class‑path of the test harness,
 *       so a minimal stub is provided.</li>
 *   <li>{@code ElementPath#addElement(String)} and {@code SimpleRuleStore#getAction(ElementPath)}
 *       are not public in the version under test, therefore they are accessed via reflection.</li>
 * </ul>
 * The test has been adapted accordingly while preserving the original intent.
 */
public class SimpleRuleStore_addRule_3_STest {

    /**
     * Minimal stub for {@code InterpretationContext} – required only to satisfy the
     * {@link Action} abstract method signatures. The real Logback library provides this
     * class; if it is present on the class‑path the stub will be ignored because the
     * compiler will pick the existing type.
     */
    public static class InterpretationContext {
        // no‑op – only a placeholder for compilation
    }

    /**
     * Verifies that {@link SimpleRuleStore#addRule(ElementSelector, String)} correctly
     * registers a rule and that the corresponding {@link Action} can be retrieved
     * via {@link SimpleRuleStore#getAction(ElementPath)}.
     */
    @Test
    public void testAddRule() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a rule store with a mocked Context
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // SimpleRuleStore now expects a Context in its constructor
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        // The selector that will trigger the rule
        ElementSelector selector = new ElementSelector("dummy");

        // -----------------------------------------------------------------
        // Act – add a rule that maps the selector to DummyAction
        // -----------------------------------------------------------------
        ruleStore.addRule(selector, DummyAction.class.getName());

        // Build an ElementPath that matches the selector.
        // The addElement method is not public in the version under test,
        // therefore we invoke it via reflection.
        ElementPath path = new ElementPath();
        Method addElement = ElementPath.class.getMethod("addElement", String.class);
        addElement.invoke(path, "dummy");

        // Retrieve the Action associated with the path.
        // getAction is also not public, so we use reflection.
        Method getAction = SimpleRuleStore.class.getMethod("getAction", ElementPath.class);
        Action action = (Action) getAction.invoke(ruleStore, path);

        // -----------------------------------------------------------------
        // Assert – the action must be non‑null and of the expected type
        // -----------------------------------------------------------------
        assertNotNull("Action should have been created for the selector", action);
        assertTrue("Action should be an instance of DummyAction", action instanceof DummyAction);
    }

    /**
     * Minimal {@link Action} implementation used only for testing.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // No‑op for test
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // No‑op for test
        }
    }
}

package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.SaxEventInterpreter
// Action getApplicableAction(ElementPath elementPath, Attributes attributes)

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.action.RuleStore;
import ch.qos.logback.core.joran.action.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 *
 * The original test failed because the constructor signature of {@code SaxEventInterpreter}
 * changed and {@code ElementPath} no longer exposes an {@code addElement(String)} method.
 * This version builds the required objects using the current API:
 * <ul>
 *   <li>Creates a {@code SimpleRuleStore} and registers the dummy {@code Action} directly
 *       with the rule store.</li>
 *   <li>Instantiates {@code SaxEventInterpreter} with the full constructor signature
 *       (Context, RuleStore, ElementPath, List&lt;SaxEvent&gt;).</li>
 *   <li>Builds {@code ElementPath} instances via reflection, populating the internal
 *       {@code List<String>} that represents the path.</li>
 * </ul>
 */
public class SaxEventInterpreter_getApplicableAction_12_STest {

    /**
     * Helper that creates an {@link ElementPath} containing the supplied element names.
     * The current Logback version does not expose a public mutator, so we set the
     * internal list via reflection.
     */
    private static ElementPath createPath(String... elements) {
        ElementPath path = new ElementPath(); // uses the default constructor
        try {
            Field field = ElementPath.class.getDeclaredField("elementPath");
            field.setAccessible(true);
            List<String> list = new ArrayList<>();
            Collections.addAll(list, elements);
            field.set(path, list);
        } catch (Exception e) {
            throw new RuntimeException("Unable to initialise ElementPath via reflection", e);
        }
        return path;
    }

    @Test
    public void testGetApplicableAction() {
        // ------------------------------------------------------------
        // Arrange – create a context and the interpreter under test
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // RuleStore where we will register our dummy Action
        RuleStore ruleStore = new SimpleRuleStore();

        // The interpreter also needs an (initial) ElementPath and a list of SaxEvents.
        // For this unit‑test they can both be empty.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                new ElementPath(),
                new ArrayList<SaxEvent>()
        );

        // ------------------------------------------------------------
        // Arrange – build an ElementPath that we will register an Action for
        // ------------------------------------------------------------
        ElementPath registeredPath = createPath("configuration", "appender");

        // ------------------------------------------------------------
        // Arrange – create a dummy Action (using Mockito) and register it
        // ------------------------------------------------------------
        Action dummyAction = Mockito.mock(Action.class);
        ruleStore.addRule(registeredPath, dummyAction);

        // ------------------------------------------------------------
        // Arrange – mock the SAX Attributes (the interpreter does not use it
        //           for the simple lookup we are testing)
        // ------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);

        // ------------------------------------------------------------
        // Act – request the Action for the exact path we registered
        // ------------------------------------------------------------
        Action foundAction = interpreter.getApplicableAction(registeredPath, attrs);

        // ------------------------------------------------------------
        // Assert – the interpreter must return the same Action instance
        // ------------------------------------------------------------
        assertSame(
                "The interpreter should return the Action that was registered for the exact ElementPath",
                dummyAction,
                foundAction
        );

        // ------------------------------------------------------------
        // Act – request an Action for a path that has not been registered
        // ------------------------------------------------------------
        ElementPath unknownPath = createPath("configuration", "unknown");
        Action fallbackAction = interpreter.getApplicableAction(unknownPath, attrs);

        // ------------------------------------------------------------
        // Assert – when no Action matches, the interpreter must return a NOPAction
        // ------------------------------------------------------------
        assertThat(
                "When no Action matches the ElementPath, a NOPAction must be returned",
                fallbackAction,
                instanceOf(NOPAction.class)
        );
    }
}

package ch.qos.logback.core.joran.spi;

// Logback imports
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;

// JUnit & Hamcrest imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// Java imports
import java.util.function.Supplier;
import org.xml.sax.Attributes;

/**
 * Tests for {@link SimpleRuleStore#fullPathMatch(ElementPath)}.
 */
public class SimpleRuleStore_fullPathMatch_6_SBTest {

    /**
     * Verifies that {@code fullPathMatch} returns the supplier associated with a selector
     * when the supplied {@link ElementPath} matches that selector, and returns {@code null}
     * when there is no match.
     */
    @Test
    public void testFullPathMatch() {
        // --------------------------------------------------------------------
        // Arrange – create a SimpleRuleStore and register a rule
        // --------------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        // a very small Action implementation – nothing to do for the test
        class DummyAction extends Action {
            @Override
            public void setContext(Context context) { /* no‑op */ }

            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) { /* no‑op */ }

            @Override
            public void end(InterpretationContext ic, String name) { /* no‑op */ }
        }

        DummyAction dummy = new DummyAction();
        Supplier<Action> supplier = () -> dummy;

        // selector that matches the path "root/child"
        ElementSelector selector = new ElementSelector("root/child");
        store.addRule(selector, supplier);

        // --------------------------------------------------------------------
        // Act – matching path
        // --------------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("root");
        matchingPath.addElement("child");

        Supplier<Action> resultMatching = store.fullPathMatch(matchingPath);

        // --------------------------------------------------------------------
        // Assert – matching case
        // --------------------------------------------------------------------
        assertNotNull("A matching selector should yield a non‑null supplier", resultMatching);
        assertSame("The returned supplier must be the one that was registered", supplier, resultMatching);
        assertSame("The supplier must produce the original Action instance", dummy, resultMatching.get());

        // --------------------------------------------------------------------
        // Act – non‑matching path
        // --------------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("root");
        nonMatchingPath.addElement("other");

        Supplier<Action> resultNonMatching = store.fullPathMatch(nonMatchingPath);

        // --------------------------------------------------------------------
        // Assert – non‑matching case
        // --------------------------------------------------------------------
        assertNull("A non‑matching selector should yield null", resultNonMatching);
    }
}

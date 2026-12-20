package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_matchActions_4_STest {

    // a minimal Action implementation – all methods are no‑ops
    private static class DummyAction extends ContextAwareBase implements Action {
        @Override public void setContext(Context context) { super.setContext(context); }
        @Override public void addError(String msg) { super.addError(msg); }
        @Override public void addInfo(String msg) { super.addInfo(msg); }
        @Override public void addWarn(String msg) { super.addWarn(msg); }
        @Override public void begin(InterpretationContext ic, String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(InterpretationContext ic, String name) {}
    }

    @Test
    public void testMatchActions() {
        // arrange – create a rule store and register a rule for a specific element path
        SimpleRuleStore store = new SimpleRuleStore();
        DummyAction expectedAction = new DummyAction();
        ElementPath matchingPath = new ElementPath("configuration", "appender");
        store.addRule(matchingPath, expectedAction);

        // act – query with a matching element path
        java.util.function.Supplier<Action> supplier = store.matchActions(new ElementPath("configuration", "appender"));

        // assert – a supplier is returned and it yields the exact Action we registered
        assertNotNull("Supplier should not be null for a matching path", supplier);
        Action suppliedAction = supplier.get();
        assertSame("The supplied Action must be the one registered with the store", expectedAction, suppliedAction);

        // act – query with a non‑matching element path
        java.util.function.Supplier<Action> nullSupplier = store.matchActions(new ElementPath("configuration", "logger"));

        // assert – no supplier is returned for a non‑matching path
        assertNull("Supplier should be null for a non‑matching path", nullSupplier);
    }
}

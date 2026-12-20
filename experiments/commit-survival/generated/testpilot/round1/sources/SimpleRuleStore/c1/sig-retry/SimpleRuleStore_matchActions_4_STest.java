package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_4_STest {

    // a minimal Action implementation – all methods are no‑ops
    private static class DummyAction extends Action {
        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }

        @Override
        public void addError(String msg) {
            super.addError(msg);
        }

        @Override
        public void addInfo(String msg) {
            super.addInfo(msg);
        }

        @Override
        public void addWarn(String msg) {
            super.addWarn(msg);
        }

        @Override
        public void begin(InterpretationContext ic, String name, org.xml.sax.Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op
        }
    }

    @Test
    public void testMatchActions() {
        // arrange – create a rule store (requires a Context) and register a rule for a specific element path
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        DummyAction expectedAction = new DummyAction();

        // build the element path "configuration/appender"
        ElementPath matchingPath = new ElementPath();
        matchingPath.add("configuration");
        matchingPath.add("appender");

        // register the rule using an ElementSelector and a Supplier<Action>
        store.addRule(new ElementSelector(matchingPath), () -> expectedAction);

        // act – query with a matching element path
        ElementPath queryPath = new ElementPath();
        queryPath.add("configuration");
        queryPath.add("appender");
        Supplier<Action> supplier = store.matchActions(queryPath);

        // assert – a supplier is returned and it yields the exact Action we registered
        assertNotNull("Supplier should not be null for a matching path", supplier);
        Action suppliedAction = supplier.get();
        assertSame("The supplied Action must be the one registered with the store", expectedAction, suppliedAction);

        // act – query with a non‑matching element path
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.add("configuration");
        nonMatchingPath.add("logger");
        Supplier<Action> nullSupplier = store.matchActions(nonMatchingPath);

        // assert – no supplier is returned for a non‑matching path
        assertNull("Supplier should be null for a non‑matching path", nullSupplier);
    }
}

package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_5_SBTest {

    @Test
    public void testMatchActions() {
        // -----------------------------------------------------------------
        // 1. Prepare a SimpleRuleStore and a dummy Action
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        DummyAction dummyAction = new DummyAction();

        // -----------------------------------------------------------------
        // 2. Register a rule for the path "root/child"
        // -----------------------------------------------------------------
        ElementPath basePath = new ElementPath();
        basePath.addElement("root");
        basePath.addElement("child");

        store.addRule(basePath, () -> dummyAction);

        // -----------------------------------------------------------------
        // 3. Direct match – the same ElementPath should return the supplier
        // -----------------------------------------------------------------
        Supplier<Action> directSupplier = store.matchActions(basePath);
        assertNotNull("Direct match should return a non‑null supplier", directSupplier);
        assertSame("Supplier should return the registered action", dummyAction, directSupplier.get());

        // -----------------------------------------------------------------
        // 4. Transparent part handling – add a transparent part and query a
        //    path that contains it. The store must ignore the transparent part
        //    and still return the same action.
        // -----------------------------------------------------------------
        store.addTransparentPathPart("transparent");

        ElementPath pathWithTransparent = new ElementPath();
        pathWithTransparent.addElement("root");
        pathWithTransparent.addElement("transparent"); // transparent part
        pathWithTransparent.addElement("child");

        Supplier<Action> transparentSupplier = store.matchActions(pathWithTransparent);
        assertNotNull("Match with transparent part should return a non‑null supplier", transparentSupplier);
        assertSame("Supplier should return the same action even when a transparent part is present",
                dummyAction, transparentSupplier.get());

        // -----------------------------------------------------------------
        // 5. No‑match case – a completely unrelated path must yield null
        // -----------------------------------------------------------------
        ElementPath unrelatedPath = new ElementPath();
        unrelatedPath.addElement("unrelated");
        Supplier<Action> nullSupplier = store.matchActions(unrelatedPath);
        assertNull("Unrelated path must not match any rule", nullSupplier);
    }

    // -----------------------------------------------------------------
    // Minimal Action implementation used for the test
    // -----------------------------------------------------------------
    private static class DummyAction extends ContextAwareBase implements Action {
        // No additional behaviour required for this test
    }
}

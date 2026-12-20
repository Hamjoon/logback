package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import org.xml.sax.Attributes;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_8_STest {

    // Simple dummy actions used for the test
    static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    static class DummyAction2 extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testPrefixMatch() {
        // SimpleRuleStore needs a Context instance
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Prefix: configuration
        ElementPath prefix1 = new ElementPath();
        prefix1.addElement("configuration");
        store.addRule(new ElementSelector(prefix1), DummyAction::new);

        // Prefix: configuration/appender
        ElementPath prefix2 = new ElementPath();
        prefix2.addElement("configuration");
        prefix2.addElement("appender");
        store.addRule(new ElementSelector(prefix2), DummyAction2::new);

        // Query that matches the longer prefix (configuration/appender/file)
        ElementPath queryLong = new ElementPath();
        queryLong.addElement("configuration");
        queryLong.addElement("appender");
        queryLong.addElement("file");

        Supplier<Action> supplierLong = store.prefixMatch(queryLong);
        assertNotNull("Expected a matching supplier for the longer prefix", supplierLong);
        Action actionLong = supplierLong.get();
        assertTrue("Expected the action from the longer prefix rule",
                actionLong instanceof DummyAction2);

        // Query that matches only the shorter prefix (configuration/logger)
        ElementPath queryShort = new ElementPath();
        queryShort.addElement("configuration");
        queryShort.addElement("logger");

        Supplier<Action> supplierShort = store.prefixMatch(queryShort);
        assertNotNull("Expected a matching supplier for the shorter prefix", supplierShort);
        Action actionShort = supplierShort.get();
        assertTrue("Expected the action from the shorter prefix rule",
                actionShort instanceof DummyAction);
    }
}

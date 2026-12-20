package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NewRuleAction}.
 *
 * <p>Three “experts” each contributed one test case for the {@code begin}
 * method – covering the two error paths (missing {@code pattern} or
 * {@code actionClass}) and the successful path.  The {@code end} and
 * {@code finish} methods are no‑ops, therefore no dedicated tests are
 * required.</p>
 *
 * <p>Only public APIs that appear in the supplied source code are used.
 * No external mocking frameworks are employed; instead, lightweight
 * concrete stubs are created for the parts of the Logback infrastructure
 * that the action interacts with.</p>
 */
public class NewRuleActionTest {

    /** Simple {@link Context} implementation – the real class is not needed for our tests. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(); }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Very small rule store that records each rule added. */
    private static class SimpleRuleStore {
        private final List<RuleRecord> records = new ArrayList<>();

        void addRule(ElementSelector selector, String actionClass) {
            records.add(new RuleRecord(selector, actionClass));
        }

        List<RuleRecord> getRecords() {
            return records;
        }

        static class RuleRecord {
            final ElementSelector selector;
            final String actionClass;

            RuleRecord(ElementSelector selector, String actionClass) {
                this.selector = selector;
                this.actionClass = actionClass;
            }
        }
    }

    /** Minimal {@link SaxEventInterpreter} that returns the {@link SimpleRuleStore}. */
    private static class SimpleSaxEventInterpreter extends SaxEventInterpreter {
        private final SimpleRuleStore ruleStore = new SimpleRuleStore();

        public SimpleSaxEventInterpreter(Context context) {
            super(context);
        }

        public SimpleRuleStore getRuleStore() {
            return ruleStore;
        }

        // The real SaxEventInterpreter has many methods; we only need the ones
        // used by NewRuleAction (i.e. getRuleStore()). The rest are left empty.
    }

    private NewRuleAction action;
    private SaxEventInterpretationContext ec;
    private SimpleSaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        // Build the minimal environment required by NewRuleAction
        Context context = new SimpleContext();
        interpreter = new SimpleSaxEventInterpreter(context);
        ec = new SaxEventInterpretationContext(context, interpreter);
        action = new NewRuleAction();
        // The Action base class expects a Context – we provide it.
        action.setContext(context);
    }

    /**
     * Expert 1 – verifies that a missing {@code pattern} attribute causes an error.
     */
    @Test
    public void testBegin_MissingPattern_TriggersError() {
        Attributes attrs = new AttributesImpl();
        // Only provide actionClass, omit pattern
        ((AttributesImpl) attrs).addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "some.ActionClass");

        action.begin(ec, "newRule", attrs);

        assertTrue("inError should be true when pattern is missing", action.inError);
        // The rule store must stay empty
        assertTrue("No rule should be added when pattern is missing",
                interpreter.getRuleStore().getRecords().isEmpty());
    }

    /**
     * Expert 2 – verifies that a missing {@code actionClass} attribute causes an error.
     */
    @Test
    public void testBegin_MissingActionClass_TriggersError() {
        Attributes attrs = new AttributesImpl();
        // Only provide pattern, omit actionClass
        ((AttributesImpl) attrs).addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "some.pattern");

        action.begin(ec, "newRule", attrs);

        assertTrue("inError should be true when actionClass is missing", action.inError);
        // The rule store must stay empty
        assertTrue("No rule should be added when actionClass is missing",
                interpreter.getRuleStore().getRecords().isEmpty());
    }

    /**
     * Expert 3 – verifies the happy path: a rule is added and no error flag is set.
     */
    @Test
    public void testBegin_ValidAttributes_AddsRuleSuccessfully() {
        Attributes attrs = new AttributesImpl();
        ((AttributesImpl) attrs).addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "logger.*");
        ((AttributesImpl) attrs).addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.joran.action.SomeAction");

        action.begin(ec, "newRule", attrs);

        assertFalse("inError should be false for a valid configuration", action.inError);
        List<SimpleRuleStore.RuleRecord> records = interpreter.getRuleStore().getRecords();
        assertEquals("Exactly one rule must be added", 1, records.size());

        SimpleRuleStore.RuleRecord rec = records.get(0);
        assertEquals("Action class name must match", "ch.qos.logback.core.joran.action.SomeAction", rec.actionClass);
        // Verify that the selector parses the pattern correctly (the selector's toString is the pattern)
        assertEquals("Selector pattern must match", "logger.*", rec.selector.toString());
    }
}

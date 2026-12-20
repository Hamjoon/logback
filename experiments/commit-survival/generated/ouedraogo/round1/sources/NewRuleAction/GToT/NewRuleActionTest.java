package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** A Testable version of NewRuleAction that records calls to addInfo / addError */
    private static class TestableNewRuleAction extends NewRuleAction {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }

    /** Minimal stub RuleStore – the real Logback RuleStore has an addRule method
     *  with the same signature used by NewRuleAction.  Here we provide a no‑op
     *  implementation that can be made to throw an exception for the error‑case test. */
    private static class DummyRuleStore {
        private final boolean shouldThrow;

        DummyRuleStore() {
            this(false);
        }

        DummyRuleStore(boolean shouldThrow) {
            this.shouldThrow = shouldThrow;
        }

        /** Mimic the real addRule signature. */
        public void addRule(ElementSelector selector, String actionClass) {
            if (shouldThrow) {
                throw new RuntimeException("simulated rule‑store failure");
            }
            // otherwise do nothing – we only need to know that the call succeeded
        }
    }

    /** Stub interpreter that returns our DummyRuleStore. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        private final DummyRuleStore ruleStore;

        DummySaxEventInterpreter() {
            this(new DummyRuleStore());
        }

        DummySaxEventInterpreter(DummyRuleStore ruleStore) {
            this.ruleStore = ruleStore;
        }

        @Override
        public DummyRuleStore getRuleStore() {
            return ruleStore;
        }
    }

    /** Helper to build a SaxEventInterpretationContext with the stub interpreter. */
    private static SaxEventInterpretationContext buildInterpretationContext(DummyRuleStore ruleStore) {
        // The Context argument is not used by NewRuleAction, therefore we can pass null.
        return new SaxEventInterpretationContext(null, new DummySaxEventInterpreter(ruleStore));
    }

    private static SaxEventInterpretationContext buildInterpretationContext() {
        return buildInterpretationContext(new DummyRuleStore());
    }

    /* --------------------------------------------------------------------- */
    /* Public methods of NewRuleAction (extracted)                           */
    /* --------------------------------------------------------------------- */
    // 1. public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes)
    // 2. public void end(SaxEventInterpretationContext ec, String n)
    // 3. public void finish(SaxEventInterpretationContext ec)

    /* --------------------------------------------------------------------- */
    /* Basic functional tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void begin_WithValidPatternAndActionClass_ShouldAddRuleAndInfo() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");

        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertFalse("inError must be false for a successful rule addition", action.inError);
        assertTrue("An info message should have been recorded",
                action.infos.stream().anyMatch(m -> m.contains("About to add new Joran parsing rule")));
        assertTrue("No errors should have been recorded", action.errors.isEmpty());
    }

    @Test
    public void begin_MissingPatternAttribute_ShouldSetError() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        // only actionClass is provided
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");

        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertTrue("inError must be true when pattern is missing", action.inError);
        assertTrue("Error message must mention missing pattern",
                action.errors.stream().anyMatch(m -> m.contains("No 'pattern' attribute")));
        assertTrue("No info messages should be recorded", action.infos.isEmpty());
    }

    @Test
    public void begin_MissingActionClassAttribute_ShouldSetError() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        // only pattern is provided
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");

        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertTrue("inError must be true when actionClass is missing", action.inError);
        assertTrue("Error message must mention missing actionClass",
                action.errors.stream().anyMatch(m -> m.contains("No 'actionClass' attribute")));
        assertTrue("No info messages should be recorded", action.infos.isEmpty());
    }

    @Test
    public void begin_EmptyPattern_ShouldTreatAsMissingAndSetError() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "   "); // whitespace considered empty by OptionHelper
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");

        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertTrue("inError must be true for empty pattern", action.inError);
        assertTrue("Error must reference missing pattern",
                action.errors.stream().anyMatch(m -> m.contains("No 'pattern' attribute")));
    }

    @Test
    public void begin_EmptyActionClass_ShouldTreatAsMissingAndSetError() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", ""); // empty string

        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertTrue("inError must be true for empty actionClass", action.inError);
        assertTrue("Error must reference missing actionClass",
                action.errors.stream().anyMatch(m -> m.contains("No 'actionClass' attribute")));
    }

    @Test
    public void begin_RuleStoreThrowsException_ShouldSetError() {
        // Arrange
        TestableNewRuleAction action = new TestableNewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");

        // RuleStore that throws on addRule
        DummyRuleStore throwingStore = new DummyRuleStore(true);
        SaxEventInterpretationContext ec = buildInterpretationContext(throwingStore);

        // Act
        action.begin(ec, "newRule", attrs);

        // Assert
        assertTrue("inError must be true when rule store throws", action.inError);
        assertTrue("Error message must mention inability to add rule",
                action.errors.stream().anyMatch(m -> m.contains("Could not add new Joran parsing rule")));
        // An info message may have been logged before the exception – that is acceptable
    }

    /* --------------------------------------------------------------------- */
    /* No‑op methods – they exist but have no behaviour to test.             */
    /* --------------------------------------------------------------------- */

    @Test
    public void end_ShouldDoNothing() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();
        // No exception expected
        action.end(ec, "newRule");
    }

    @Test
    public void finish_ShouldDoNothing() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();
        // No exception expected
        action.finish(ec);
    }
}

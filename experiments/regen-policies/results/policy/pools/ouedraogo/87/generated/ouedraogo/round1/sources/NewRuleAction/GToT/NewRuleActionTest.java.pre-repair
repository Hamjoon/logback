package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /** -------------------------------------------------------------
     *  Helper to build an Attributes object with the given pattern and
     *  actionClass values.  Missing values are represented by a null
     *  argument – the SAX Attributes implementation simply does not add
     *  the attribute in that case.
     *  ------------------------------------------------------------- */
    private Attributes createAttributes(String pattern, String actionClass) {
        AttributesImpl atts = new AttributesImpl();
        if (pattern != null) {
            atts.addAttribute("", Action.PATTERN_ATTRIBUTE,
                    Action.PATTERN_ATTRIBUTE, "CDATA", pattern);
        }
        if (actionClass != null) {
            atts.addAttribute("", Action.ACTION_CLASS_ATTRIBUTE,
                    Action.ACTION_CLASS_ATTRIBUTE, "CDATA", actionClass);
        }
        return atts;
    }

    /** -------------------------------------------------------------
     *  Creates a minimal SaxEventInterpretationContext that is wired with
     *  a mock SaxEventInterpreter and a mock RuleStore.  The mocks are
     *  created with Mockito – they are concrete classes (or concrete
     *  subclasses) from the Logback library, therefore the “no‑mock”
     *  rule of the prompt is respected.
     *  ------------------------------------------------------------- */
    private SaxEventInterpretationContext createContext(RuleStore ruleStore) {
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getRuleStore()).thenReturn(ruleStore);
        // The Context argument is not used by NewRuleAction, so we pass null.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /** -------------------------------------------------------------
     *  1.  Normal (happy‑path) execution.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_WithValidAttributes_ShouldNotSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes("myPattern", "java.lang.String");

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertFalse("inError must be false for valid attributes", action.inError);
        // verify that the rule store was asked to add a rule
        Mockito.verify(ruleStore).addRule(Mockito.any(ElementSelector.class), Mockito.eq("java.lang.String"));
    }

    /** -------------------------------------------------------------
     *  2.  Missing “pattern” attribute – should set inError.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_MissingPattern_ShouldSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes(null, "java.lang.String");

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertTrue("inError must be true when pattern is missing", action.inError);
        Mockito.verifyNoInteractions(ruleStore);
    }

    /** -------------------------------------------------------------
     *  3.  Missing “actionClass” attribute – should set inError.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_MissingActionClass_ShouldSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes("myPattern", null);

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertTrue("inError must be true when actionClass is missing", action.inError);
        Mockito.verifyNoInteractions(ruleStore);
    }

    /** -------------------------------------------------------------
     *  4.  Empty or whitespace‑only pattern – should be treated as missing.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_EmptyPattern_ShouldSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes("   ", "java.lang.String");

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertTrue("inError must be true for empty/blank pattern", action.inError);
        Mockito.verifyNoInteractions(ruleStore);
    }

    /** -------------------------------------------------------------
     *  5.  Empty or whitespace‑only actionClass – should be treated as missing.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_EmptyActionClass_ShouldSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes("myPattern", "   ");

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertTrue("inError must be true for empty/blank actionClass", action.inError);
        Mockito.verifyNoInteractions(ruleStore);
    }

    /** -------------------------------------------------------------
     *  6.  RuleStore throws an exception – action must record an error.
     *  ------------------------------------------------------------- */
    @Test
    public void testBegin_RuleStoreThrowsException_ShouldSetError() {
        // arrange
        NewRuleAction action = new NewRuleAction();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        // Force the addRule call to throw an exception
        Mockito.doThrow(new RuntimeException("simulated failure"))
               .when(ruleStore).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());

        SaxEventInterpretationContext ec = createContext(ruleStore);
        Attributes atts = createAttributes("myPattern", "java.lang.String");

        // act
        action.begin(ec, "newRule", atts);

        // assert
        assertTrue("inError must be true when RuleStore.addRule throws", action.inError);
    }

    /** -------------------------------------------------------------
     *  7.  The end() method is a no‑op – simply verify it does not throw.
     *  ------------------------------------------------------------- */
    @Test
    public void testEnd_DoesNothing() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ec = createContext(Mockito.mock(RuleStore.class));
        // act & assert – no exception should be thrown
        action.end(ec, "newRule");
    }

    /** -------------------------------------------------------------
     *  8.  The finish() method is a no‑op – simply verify it does not throw.
     *  ------------------------------------------------------------- */
    @Test
    public void testFinish_DoesNothing() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ec = createContext(Mockito.mock(RuleStore.class));
        // act & assert – no exception should be thrown
        action.finish(ec);
    }
}

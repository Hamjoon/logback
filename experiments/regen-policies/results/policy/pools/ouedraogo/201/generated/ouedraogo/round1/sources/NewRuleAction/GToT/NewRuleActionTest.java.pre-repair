package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /** Helper to read the package‑private inError flag via reflection. */
    private boolean getInError(NewRuleAction action) throws Exception {
        java.lang.reflect.Field f = NewRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (Boolean) f.get(action);
    }

    /* --------------------------------------------------------------------- */
    /*  Basic usage tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void basicBeginDoesNotThrowWhenPatternAndActionClassProvided() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        // Null interpreter – we only verify that no exception is thrown up to the
        // point where the interpreter would be used.
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);
        action.begin(ec, "newRule", attrs);
        // No assertion – success is the lack of an exception.
    }

    @Test
    public void basicEndDoesNotThrow() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);
        action.end(ec, "newRule");
    }

    @Test
    public void basicFinishDoesNotThrow() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);
        action.finish(ec);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / error handling tests                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void beginSetsErrorWhenPatternMissing() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();               // no pattern attribute
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginSetsErrorWhenPatternEmpty() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginSetsErrorWhenPatternAllSpaces() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "   ");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginSetsErrorWhenActionClassMissing() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        // No ACTION_CLASS_ATTRIBUTE
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginSetsErrorWhenActionClassEmpty() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginSetsErrorWhenActionClassAllSpaces() throws Exception {
        NewRuleAction action = new NewRuleAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "myPattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "   ");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs);
        assertTrue(getInError(action));
    }

    @Test
    public void beginResetsErrorFlagOnSubsequentCalls() throws Exception {
        NewRuleAction action = new NewRuleAction();

        // First call – error (missing pattern)
        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        SaxEventInterpretationContext ec = new SaxEventInterpretContext(null, null);
        action.begin(ec, "newRule", attrs1);
        assertTrue(getInError(action));

        // Second call – valid attributes (no interpreter usage)
        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "p");
        attrs2.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        action.begin(ec, "newRule", attrs2);
        // The successful path does **not** set inError, therefore it must be false now.
        assertFalse(getInError(action));
    }

    @Test
    public void endDoesNotThrowEvenWhenContextIsNull() {
        NewRuleAction action = new NewRuleAction();
        action.end(null, "newRule");
    }

    @Test
    public void finishDoesNotThrowEvenWhenContextIsNull() {
        NewRuleAction action = new NewRuleAction();
        action.finish(null);
    }
}

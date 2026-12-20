package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /** Helper to read the package‑private {@code inError} flag via reflection. */
    private boolean getInError(NewRuleAction action) throws Exception {
        Field f = NewRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(action);
    }

    /** Helper to obtain the last error message recorded in the context (if any). */
    private String getLastErrorMessage(Context ctx) {
        StatusManager sm = ctx.getStatusManager();
        if (sm == null) {
            return null;
        }
        List<Status> list = sm.getCopyOfStatusList();
        for (int i = list.size() - 1; i >= 0; i--) {
            Status s = list.get(i);
            if (s.getLevel() == Status.ERROR) {
                return s.getMessage();
            }
        }
        return null;
    }

    /** Helper to obtain the last info message recorded in the context (if any). */
    private String getLastInfoMessage(Context ctx) {
        StatusManager sm = ctx.getStatusManager();
        if (sm == null) {
            return null;
        }
        List<Status> list = sm.getCopyOfStatusList();
        for (int i = list.size() - 1; i >= 0; i--) {
            Status s = list.get(i);
            if (s.getLevel() == Status.INFO) {
                return s.getMessage();
            }
        }
        return null;
    }

    /** Builds a bare‑bones {@link SaxEventInterpretationContext} that contains a *real* interpreter.
     *  The real interpreter is created with a {@link ContextBase}.  This is sufficient for the
     *  “happy‑path” test because the interpreter’s {@code getRuleStore()} implementation does not
     *  throw an exception. */
    private SaxEventInterpretationContext buildContextWithRealInterpreter() {
        Context ctx = new ContextBase();
        // The SaxEventInterpreter constructor that takes a Context is public in Logback.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Builds a context whose interpreter is deliberately {@code null}.  This forces a
     *  {@link NullPointerException} inside {@code NewRuleAction.begin(...)} which is caught and
     *  turned into an error status. */
    private SaxEventInterpretationContext buildContextWithNullInterpreter() {
        Context ctx = new ContextBase();
        return new SaxEventInterpretationContext(ctx, null);
    }

    @Test
    public void beginShouldSetErrorWhenPatternIsMissing() throws Exception {
        NewRuleAction action = new NewRuleAction();

        // attributes: only actionClass is present
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "some.ActionClass");

        SaxEventInterpretationContext ec = buildContextWithRealInterpreter();

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when pattern attribute is missing", getInError(action));
        String err = getLastErrorMessage(ec.getContext());
        assertNotNull("An error status must be recorded", err);
        assertTrue(err.contains("No 'pattern' attribute"));
    }

    @Test
    public void beginShouldSetErrorWhenActionClassIsMissing() throws Exception {
        NewRuleAction action = new NewRuleAction();

        // attributes: only pattern is present
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "my.pattern");

        SaxEventInterpretationContext ec = buildContextWithRealInterpreter();

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when actionClass attribute is missing", getInError(action));
        String err = getLastErrorMessage(ec.getContext());
        assertNotNull("An error status must be recorded", err);
        assertTrue(err.contains("No 'actionClass' attribute"));
    }

    @Test
    public void beginShouldAddRuleWhenBothAttributesArePresent() throws Exception {
        NewRuleAction action = new NewRuleAction();

        // both attributes are supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "my.pattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.joran.action.NopAction");

        SaxEventInterpretationContext ec = buildContextWithRealInterpreter();

        action.begin(ec, "newRule", attrs);

        assertFalse("inError must be false when rule is added successfully", getInError(action));
        String info = getLastInfoMessage(ec.getContext());
        assertNotNull("An info status must be recorded", info);
        assertTrue(info.contains("About to add new Joran parsing rule"));
    }

    @Test
    public void beginShouldHandleExceptionDuringRuleAddition() throws Exception {
        NewRuleAction action = new NewRuleAction();

        // both attributes are supplied – the interpreter is null, causing NPE inside begin()
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "my.pattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.joran.action.NopAction");

        SaxEventInterpretationContext ec = buildContextWithNullInterpreter();

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when an exception occurs while adding the rule", getInError(action));
        String err = getLastErrorMessage(ec.getContext());
        assertNotNull("An error status must be recorded", err);
        assertTrue(err.contains("Could not add new Joran parsing rule"));
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /**
     * Helper method to create a NewRuleAction with a fresh instance.
     */
    private NewRuleAction createAction() {
        return new NewRuleAction();
    }

    /**
     * The <code>begin</code> method should set the internal <code>inError</code>
     * flag to <code>true</code> when the required "pattern" attribute is missing,
     * empty or consists only of whitespace.
     */
    @Test
    public void testBegin_MissingPatternAttribute() {
        // Arrange
        NewRuleAction action = createAction();
        AttributesImpl attributes = new AttributesImpl(); // no attributes at all

        // Act
        action.begin(null, "newRule", attributes);

        // Assert
        assertTrue("inError must be true when 'pattern' attribute is missing", action.inError);
    }

    /**
     * The <code>begin</code> method should also set <code>inError</code> to
     * <code>true</code> when the "pattern" attribute is present but empty
     * (zero‑length string) or contains only blanks.
     */
    @Test
    public void testBegin_EmptyPatternAttribute() {
        // Arrange
        NewRuleAction action = createAction();
        AttributesImpl attributes = new AttributesImpl();
        // pattern = "" (empty)
        attributes.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "");
        // actionClass = a dummy non‑empty value (required to pass the second check)
        attributes.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "dummy.ActionClass");

        // Act
        action.begin(null, "newRule", attributes);

        // Assert
        assertTrue("inError must be true when 'pattern' attribute is empty", action.inError);
    }

    /**
     * The <code>begin</code> method should set <code>inError</code> to
     * <code>true</code> when the required "actionClass" attribute is missing,
     * empty or consists only of whitespace.
     */
    @Test
    public void testBegin_MissingActionClassAttribute() {
        // Arrange
        NewRuleAction action = createAction();
        AttributesImpl attributes = new AttributesImpl();
        // Provide a valid pattern so that the method reaches the second validation
        attributes.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "somePattern");
        // No actionClass attribute supplied

        // Act
        action.begin(null, "newRule", attributes);

        // Assert
        assertTrue("inError must be true when 'actionClass' attribute is missing", action.inError);
    }

    /**
     * The <code>begin</code> method should also set <code>inError</code> to
     * <code>true</code> when the "actionClass" attribute is present but empty
     * (zero‑length string) or contains only blanks.
     */
    @Test
    public void testBegin_EmptyActionClassAttribute() {
        // Arrange
        NewRuleAction action = createAction();
        AttributesImpl attributes = new AttributesImpl();
        // Valid pattern
        attributes.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "somePattern");
        // actionClass = "" (empty)
        attributes.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "");

        // Act
        action.begin(null, "newRule", attributes);

        // Assert
        assertTrue("inError must be true when 'actionClass' attribute is empty", action.inError);
    }

    /**
     * The <code>end</code> method is a no‑op. The test simply verifies that
     * invoking it does not throw any exception.
     */
    @Test
    public void testEnd_DoesNotThrow() {
        // Arrange
        NewRuleAction action = createAction();

        // Act & Assert – no exception should be thrown
        action.end(null, "newRule");
    }

    /**
     * The <code>finish</code> method is also a no‑op. The test simply verifies
     * that invoking it does not throw any exception.
     */
    @Test
    public void testFinish_DoesNotThrow() {
        // Arrange
        NewRuleAction action = createAction();

        // Act & Assert – no exception should be thrown
        action.finish(null);
    }

    /**
     * Verify the public method signatures of {@link NewRuleAction}.
     * This test does not execute the methods; it merely ensures that the
     * expected signatures are present and accessible.
     */
    @Test
    public void testPublicMethodSignatures() throws NoSuchMethodException {
        Class<NewRuleAction> clazz = NewRuleAction.class;

        // begin(SaxEventInterpretationContext, String, Attributes)
        assertNotNull(clazz.getMethod("begin",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class));

        // end(SaxEventInterpretationContext, String)
        assertNotNull(clazz.getMethod("end",
                SaxEventInterpretationContext.class,
                String.class));

        // finish(SaxEventInterpretationContext)
        assertNotNull(clazz.getMethod("finish",
                SaxEventInterpretationContext.class));
    }
}

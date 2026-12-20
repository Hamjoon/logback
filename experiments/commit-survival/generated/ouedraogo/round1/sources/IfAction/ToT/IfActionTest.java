package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfAction}.
 *
 * <p>The tests are written from the point of view of three independent
 * “experts”.  Each expert contributes one test case for each public‑or‑protected
 * behaviour of {@code IfAction}.  The final file aggregates all those cases
 * into a single, self‑contained test class.</p>
 */
public class IfActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link IfAction}
     * visible for testing.
     */
    private static class TestableIfAction extends IfAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Expert 1 – happy‑path test for {@code validPreconditions}.
     *
     * <p>When the required {@code condition} attribute is present,
     * {@link PreconditionValidator#generic(String)} should succeed and
     * {@code validPreconditions} must return {@code true}.</p>
     */
    @Test
    public void expert1_validPreconditions_withConditionAttribute_returnsTrue() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("validPreconditions should be true when the condition attribute is present", result);
    }

    /**
     * Expert 2 – negative test for {@code validPreconditions}.
     *
     * <p>If the {@code condition} attribute is absent, the generic
     * validation performed by {@link PreconditionValidator} must fail,
     * therefore {@code validPreconditions} should return {@code false}.</p>
     */
    @Test
    public void expert2_validPreconditions_withoutConditionAttribute_returnsFalse() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl(); // empty – no attributes

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertFalse("validPreconditions should be false when the condition attribute is missing", result);
    }

    /**
     * Expert 3 – edge case for {@code validPreconditions} where the
     * attribute is present but its value is {@code null}.
     *
     * <p>XML parsers never give a {@code null} value, but the code under test
     * does not guard against it.  The validator treats a {@code null} value as
     * “attribute present”, therefore the method should still return {@code true}.</p>
     */
    @Test
    public void expert3_validPreconditions_conditionAttributeWithNullValue_returnsTrue() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // AttributesImpl does not allow a null value; we therefore create a tiny custom
        // implementation that returns null for the attribute value.
        Attributes attrs = new Attributes() {
            @Override public int getLength() { return 1; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return IfAction.CONDITION_ATTRIBUTE; }
            @Override public String getType(int index) { return "CDATA"; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return 0; }
            @Override public int getIndex(String qName) { return 0; }
            @Override public String getType(String uri, String localName) { return "CDATA"; }
            @Override public String getType(String qName) { return "CDATA"; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        };

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("validPreconditions should be true when the attribute exists even if its value is null", result);
    }

    /**
     * Expert 1 – basic test for {@code buildCurrentModel}.
     *
     * <p>Ensures that an {@link IfModel} is created, that the condition
     * attribute value is transferred correctly, and that a new instance is
     * returned on each call.</p>
     */
    @Test
    public void expert1_buildCurrentModel_populatesCondition_andReturnsIfModel() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "myCondition");

        // Act
        Model model1 = action.callBuildCurrentModel(ctx, "if", attrs);
        Model model2 = action.callBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model must not be null", model1);
        assertTrue("Returned model must be an instance of IfModel", model1 instanceof IfModel);
        IfModel ifModel = (IfModel) model1;
        assertEquals("Condition must be copied from attribute", "myCondition", ifModel.getCondition());

        // Verify that each invocation creates a fresh object
        assertNotSame("Two calls must produce distinct model instances", model1, model2);
    }

    /**
     * Expert 2 – edge case where the {@code condition} attribute is missing.
     *
     * <p>The method should still create an {@link IfModel} whose condition
     * is {@code null} (the default value returned by {@code Attributes#getValue}
     * when the attribute is absent).</p>
     */
    @Test
    public void expert2_buildCurrentModel_withoutConditionAttribute_conditionIsNull() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl(); // no attributes

        // Act
        Model model = action.callBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertTrue("Model must be an IfModel even when condition attribute is missing", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is absent", ifModel.getCondition());
    }

    /**
     * Expert 3 – verifies that {@code buildCurrentModel} does not interact
     * with the {@link SaxEventInterpretationContext}'s model stack.
     *
     * <p>The method is pure; after the call the stack must remain unchanged.</p>
     */
    @Test
    public void expert3_buildCurrentModel_doesNotModifyContextStack() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // Push a dummy model onto the context stack
        Model dummy = new Model();
        ctx.pushModel(dummy);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond");

        // Act
        action.callBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertFalse("Context model stack should not be empty after operation", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertSame("Top of the stack must still be the original dummy model", dummy, top);
    }
}

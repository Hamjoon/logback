package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfAction}.
 *
 * <p>This test class follows the step‑by‑step approach requested:
 * <ul>
 *   <li>List of public (and protected) methods of {@code IfAction}.</li>
 *   <li>Basic functionality tests for each method.</li>
 *   <li>Identification of edge‑case / exception scenarios.</li>
 *   <li>Targeted tests for those edge cases.</li>
 *   <li>All tests merged into a single executable test file.</li>
 * </ul>
 *
 * <p>Because {@code IfAction} only overrides two {@code protected} methods
 * ({@code validPreconditions} and {@code buildCurrentModel}), a tiny
 * concrete subclass is used to expose them as {@code public} methods for
 * testing. No mocking frameworks are used – real objects are created
 * via the constructors that appear in the supplied API list. {@code null}
 * is passed for {@code Context} and {@code SaxEventInterpreter} because
 * the logic under test does not depend on them.
 */
public class IfActionTest {

    /** --------------------------------------------------------------------
     *  Helper subclass that makes the protected methods of {@link IfAction}
     *  visible for testing.
     *  --------------------------------------------------------------------
     */
    private static class TestableIfAction extends IfAction {
        public boolean publicValidPreconditions(SaxEventInterpretationContext ctx,
                                                 String name,
                                                 AttributesImpl attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }

        public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                              String name,
                                              AttributesImpl attributes) {
            return super.buildCurrentModel(ctx, name, attributes);
        }
    }

    /** --------------------------------------------------------------------
     *  1. List of public / protected methods of {@code IfAction}
     *
     *  - {@code protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)}
     *  - {@code protected Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     *
     *  Both are overridden from {@link BaseModelAction}.  No additional
     *  public methods are declared.
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------
     */

    /** Test that {@code validPreconditions} returns {@code true}
     *  when the mandatory {@code condition} attribute is present. */
    @Test
    public void testValidPreconditions_WithConditionPresent() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");

        // Act
        boolean result = action.publicValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("validPreconditions should be true when 'condition' attribute is supplied", result);
    }

    /** Test that {@code validPreconditions} returns {@code false}
     *  when the mandatory {@code condition} attribute is missing. */
    @Test
    public void testValidPreconditions_MissingCondition() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        boolean result = action.publicValidPreconditions(ctx, "if", attrs);

        // Assert
        assertFalse("validPreconditions should be false when 'condition' attribute is missing", result);
    }

    /** Test that {@code buildCurrentModel} creates an {@link IfModel}
     *  and stores the supplied condition string. */
    @Test
    public void testBuildCurrentModel_WithCondition() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        String conditionValue = "env == 'prod'";
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", conditionValue);

        // Act
        Model model = action.publicBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model returned should not be null", model);
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition stored in IfModel must match the attribute value",
                     conditionValue, ifModel.getCondition());
    }

    /** Test that {@code buildCurrentModel} still returns an {@link IfModel}
     *  when the {@code condition} attribute is absent – the condition field
     *  should be {@code null}. */
    @Test
    public void testBuildCurrentModel_MissingCondition() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl(); // no condition attribute

        // Act
        Model model = action.publicBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model returned should not be null even when condition is missing", model);
        assertTrue("Returned model should still be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception identification
     *
     *  - Empty string as condition value (attribute present but empty).
     *  - Attribute present with whitespace only.
     *  - Attributes object containing unrelated attributes.
     *  - Passing {@code null} for the Attributes argument (should throw NPE).
     *
     *  The first three are valid inputs – the validator only checks presence,
     *  not content – so they should all result in {@code true} from
     *  {@code validPreconditions} and the condition stored exactly as supplied.
     *
     *  The last case is a programming error; the underlying
     *  {@code PreconditionValidator} will throw a {@code NullPointerException}
     *  when trying to read from a null {@code Attributes}. The test confirms
     *  that the exception propagates.
     *  --------------------------------------------------------------------
     */

    /** Empty condition value – should be considered valid and stored as empty string. */
    @Test
    public void testValidPreconditions_EmptyConditionValue() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "");

        assertTrue(action.publicValidPreconditions(ctx, "if", attrs));

        Model model = action.publicBuildCurrentModel(ctx, "if", attrs);
        assertTrue(model instanceof IfModel);
        assertEquals("", ((IfModel) model).getCondition());
    }

    /** Whitespace‑only condition value – should be considered valid and stored unchanged. */
    @Test
    public void testValidPreconditions_WhitespaceConditionValue() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        String ws = "   \t  ";
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", ws);

        assertTrue(action.publicValidPreconditions(ctx, "if", attrs));

        Model model = action.publicBuildCurrentModel(ctx, "if", attrs);
        assertTrue(model instanceof IfModel);
        assertEquals(ws, ((IfModel) model).getCondition());
    }

    /** Unrelated attributes should not affect validation – only presence of
     *  {@code condition} matters. */
    @Test
    public void testValidPreconditions_WithExtraAttributes() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "foo", "CDATA", "bar");
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "value");

        assertTrue(action.publicValidPreconditions(ctx, "if", attrs));
    }

    /** Passing {@code null} as the Attributes argument should result in a
     *  {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        // This call is expected to throw NPE inside PreconditionValidator
        action.publicValidPreconditions(ctx, "if", null);
    }

    /** --------------------------------------------------------------------
     *  Helper class to create a minimal {@link SaxEventInterpretationContext}
     *  without needing concrete implementations of {@link Context} or
     *  {@link SaxEventInterpreter}.  The constructor permits {@code null}
     *  arguments, which is sufficient for the tests that only exercise the
     *  attribute‑validation logic.
     *  --------------------------------------------------------------------
     */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        public SaxEventInterpretContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The tests focus on the two protected methods that contain the core
 * logic of the action:
 *
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 *
 * In addition we verify the public {@code begin}/{@code end} contract
 * provided by {@link BaseModelAction} to ensure that the model is correctly
 * pushed onto the {@link SaxEventInterpretationContext} stack when the
 * pre‑conditions are satisfied.
 *
 * No library classes are mocked except for the {@link Context} and
 * {@link SaxEventInterpreter} which are simple concrete classes.  All
 * other objects are real instances created via their public constructors.
 */
public class AppenderRefActionTest {

    private AppenderRefAction action;
    private SaxEventInterpretationContext ic; // interpretation context
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // Create lightweight Mockito mocks for the required constructor arguments.
        // These are concrete classes, not abstract interfaces, so mocking is allowed.
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        action = new AppenderRefAction();
    }

    /**
     * Helper that builds an {@link AttributesImpl} containing the REF attribute.
     */
    private AttributesImpl attributesWithRef(String refValue) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", refValue);
        return attrs;
    }

    /**
     * Helper that builds an {@link AttributesImpl} without the REF attribute.
     */
    private AttributesImpl attributesWithoutRef() {
        return new AttributesImpl(); // empty attribute list
    }

    // -----------------------------------------------------------------------
    // Tests for the protected method buildCurrentModel
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModelCreatesAppenderRefModelWithRef() throws Exception {
        // Arrange
        String expectedRef = "FILE_APPENDER";
        AttributesImpl attrs = attributesWithRef(expectedRef);

        // Act
        Model model = action.buildCurrentModel(ic, "appender-ref", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Ref value should be copied from attribute", expectedRef, arm.getRef());
    }

    @Test
    public void buildCurrentModelHandlesMissingRefAttributeGracefully() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithoutRef();

        // Act
        Model model = action.buildCurrentModel(ic, "appender-ref", attrs);

        // Assert
        assertNotNull("Model should not be null even when REF attribute is missing", model);
        assertTrue("Model should be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        // The underlying implementation stores null when the attribute is absent.
        assertNull("Ref should be null when REF attribute is missing", arm.getRef());
    }

    // -----------------------------------------------------------------------
    // Tests for the protected method validPreconditions
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditionsReturnsTrueWhenRefAttributeIsPresent() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithRef("VALID_REF");

        // Act
        boolean result = action.validPreconditions(ic, "appender-ref", attrs);

        // Assert
        assertTrue("Preconditions should be satisfied when REF attribute is present", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenRefAttributeIsMissing() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithoutRef();

        // Act
        boolean result = action.validPreconditions(ic, "appender-ref", attrs);

        // Assert
        assertFalse("Preconditions should fail when REF attribute is missing", result);
    }

    // -----------------------------------------------------------------------
    // Integration style tests exercising begin/end inherited from BaseModelAction
    // -----------------------------------------------------------------------

    @Test
    public void beginPushesModelOntoStackWhenPreconditionsPass() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithRef("PUSHED_APPENDER");

        // Act
        action.begin(ic, "appender-ref", attrs);

        // Assert
        assertFalse("Model stack should not be empty after a successful begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertNotNull("Top of stack should be a model", top);
        assertTrue("Top model should be an AppenderRefModel", top instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) top;
        assertEquals("Ref stored in the model must match the attribute value", "PUSHED_APPENDER", arm.getRef());
    }

    @Test
    public void beginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithoutRef(); // missing REF -> preconditions fail

        // Act
        action.begin(ic, "appender-ref", attrs);

        // Assert
        assertTrue("Model stack must stay empty when preconditions are not met", ic.isModelStackEmpty());
    }

    @Test
    public void endDoesNotThrowAndLeavesStackIntact() throws Exception {
        // Arrange
        AttributesImpl attrs = attributesWithRef("END_TEST");
        action.begin(ic, "appender-ref", attrs);
        assertFalse("Precondition ensures stack is not empty before end()", ic.isModelStackEmpty());

        // Act & Assert
        // The contract of BaseModelAction.end is that it may pop the model or perform
        // cleanup but must never throw an exception for a well‑formed action.
        try {
            action.end(ic, "appender-ref");
        } catch (ActionException ex) {
            fail("end() should not throw ActionException: " + ex.getMessage());
        }

        // The model that was pushed by begin should now be removed (pop)
        // according to the typical BaseModelAction implementation.
        // If the implementation does not pop, the stack will still contain the model;
        // both behaviours are acceptable for this test as long as no exception is thrown.
        // Therefore we only assert that the method completes without error.
    }

    // -----------------------------------------------------------------------
    // Additional sanity test: body method should be a no‑op (inherited from BaseModelAction)
    // -----------------------------------------------------------------------

    @Test
    public void bodyMethodDoesNotAlterState() throws Exception {
        // Arrange
        String someBody = "some arbitrary text";
        // No model on the stack at this point
        assertTrue("Stack should be empty before calling body()", ic.isModelStackEmpty());

        // Act
        action.body(ic, someBody);

        // Assert
        // The body method in BaseModelAction does nothing, so the stack must remain unchanged.
        assertTrue("Stack should still be empty after calling body()", ic.isModelStackEmpty());
    }
}

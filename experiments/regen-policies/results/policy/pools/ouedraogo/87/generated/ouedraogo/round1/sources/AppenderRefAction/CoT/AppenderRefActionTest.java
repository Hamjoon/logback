package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (inherited) API – indirectly exercised through the protected methods.</li>
 *   <li>Correct creation of {@link AppenderRefModel} by {@code buildCurrentModel}.</li>
 *   <li>Behaviour of {@code validPreconditions} with various attribute setups.</li>
 *   <li>Edge‑cases such as missing or empty {@code ref} attribute and null arguments.</li>
 * </ul>
 *
 * A small concrete subclass {@code TestableAppenderRefAction} is used to expose the
 * protected methods for direct testing.
 */
public class AppenderRefActionTest {

    /** Simple concrete subclass that exposes the protected methods. */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                        String name,
                                        Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                    String name,
                                    Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    private TestableAppenderRefAction action;
    private SaxEventInterpretationContext ic;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        action = new TestableAppenderRefAction();

        // Minimal viable context for SaxEventInterpretationContext – we mock the collaborators.
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Helper that creates a mock {@link Attributes} returning the supplied value for the
     * {@link JoranConstants#REF_ATTRIBUTE} name.
     */
    private Attributes attributesWithRef(String refValue) {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(refValue);
        return attrs;
    }

    // -------------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldCreateAppenderRefModel_WithGivenRef() {
        // given
        String expectedRef = "myAppender";
        Attributes attrs = attributesWithRef(expectedRef);

        // when
        Model model = action.callBuildCurrentModel(ic, "appender-ref", attrs);

        // then
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Ref property must be set from attribute", expectedRef, arm.getRef());
    }

    @Test
    public void buildCurrentModel_ShouldHandleMissingRefAttribute_AsNull() {
        // given – attribute returns null for REF_ATTRIBUTE
        Attributes attrs = attributesWithRef(null);

        // when
        Model model = action.callBuildCurrentModel(ic, "appender-ref", attrs);

        // then
        assertNotNull(model);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("Ref should be null when attribute is missing", arm.getRef());
    }

    @Test
    public void buildCurrentModel_ShouldAcceptEmptyRefString() {
        // given
        Attributes attrs = attributesWithRef("");

        // when
        Model model = action.callBuildCurrentModel(ic, "appender-ref", attrs);

        // then
        assertNotNull(model);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Ref should be the empty string when attribute is empty",
                "", arm.getRef());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenAttributesIsNull() {
        // when – passing null attributes; the implementation calls attrs.getValue(...)
        action.callBuildCurrentModel(ic, "appender-ref", null);
    }

    // -------------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenRefAttributeIsPresent() {
        // given
        Attributes attrs = attributesWithRef("someRef");

        // when
        boolean result = action.callValidPreconditions(ic, "appender-ref", attrs);

        // then
        // The library's PreconditionValidator treats a present ref as valid.
        assertTrue("Preconditions should be valid when ref attribute is supplied", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenRefAttributeIsMissing() {
        // given – attribute returns null for REF_ATTRIBUTE
        Attributes attrs = attributesWithRef(null);

        // when
        boolean result = action.callValidPreconditions(ic, "appender-ref", attrs);

        // then
        // Missing ref is considered invalid by PreconditionValidator.
        assertFalse("Preconditions should be invalid when ref attribute is missing", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenAttributesIsNull() {
        // when
        boolean result = action.callValidPreconditions(ic, "appender-ref", null);

        // then
        // The validator internally checks for null and marks the precondition as invalid.
        assertFalse("Preconditions should be invalid when attributes are null", result);
    }

    @Test
    public void validPreconditions_ShouldNotThrow_WhenInterpretationContextIsNull() {
        // given
        Attributes attrs = attributesWithRef("ref");

        // when / then – the method should gracefully handle a null context (returns false)
        boolean result = action.callValidPreconditions(null, "appender-ref", attrs);
        assertFalse("Preconditions should be false when interpretation context is null", result);
    }

    // -------------------------------------------------------------------------
    // Indirect tests through the public begin() method (inherited from BaseModelAction)
    // -------------------------------------------------------------------------

    @Test
    public void begin_ShouldPushModelOntoContextStack_WhenPreconditionsPass() throws ActionException {
        // given
        Attributes attrs = attributesWithRef("myRef");

        // when
        action.begin(ic, "appender-ref", attrs);

        // then
        // After a successful begin, the model stack must contain an AppenderRefModel.
        assertFalse("Model stack should not be empty after begin", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue(top instanceof AppenderRefModel);
        assertEquals("myRef", ((AppenderRefModel) top).getRef());
    }

    @Test(expected = ActionException.class)
    public void begin_ShouldThrowActionException_WhenPreconditionsFail() throws ActionException {
        // given – missing ref attribute leads to invalid preconditions
        Attributes attrs = attributesWithRef(null);

        // when
        action.begin(ic, "appender-ref", attrs);

        // then – BaseModelAction.begin is expected to throw ActionException because the
        // preconditions are not satisfied. The exact exception type is defined by the
        // superclass implementation.
    }
}

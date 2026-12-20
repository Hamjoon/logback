package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The class under test has only two protected methods that contain the
 * actual logic:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – validates the presence of the
 *       {@code ref} attribute.</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link AppenderRefModel}
 *       and sets its {@code ref} property.</li>
 * </ul>
 *
 * Because the methods are protected we expose them through a small concrete
 * subclass that forwards the calls.  The tests use only the public API of
 * the surrounding library (no additional mocking) and concentrate on the
 * normal flow as well as on edge‑cases such as missing or empty attributes.
 */
public class AppenderRefActionTest {

    /**
     * Small concrete subclass that makes the protected methods of
     * {@link AppenderRefAction} publicly accessible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The constructor only needs a {@code Context} and a {@code SaxEventInterpreter};
     * both can be {@code null} for the purpose of these tests because the
     * methods under test never touch the context.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * -----------------------------------------------------------------
     *  Tests for {@code validPreconditions(...)}
     * -----------------------------------------------------------------
     */

    @Test
    public void validPreconditions_returnsTrueWhenRefAttributeIsPresent() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");
        SaxEventInterpretationContext ctx = createContext();

        // act
        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);

        // assert
        assertTrue("Preconditions should be valid when a non‑empty ref attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefAttributeIsMissing() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        SaxEventInterpretationContext ctx = createContext();

        // act
        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);

        // assert
        assertFalse("Preconditions should be invalid when the ref attribute is absent", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefAttributeIsEmpty() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "   "); // whitespace only
        SaxEventInterpretationContext ctx = createContext();

        // act
        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);

        // assert
        assertFalse("Preconditions should be invalid when the ref attribute is empty or whitespace", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createContext();

        // act – should throw NPE because the method dereferences the Attributes object
        action.callValidPreconditions(ctx, "appender-ref", null);
    }

    /**
     * -----------------------------------------------------------------
     *  Tests for {@code buildCurrentModel(...)}
     * -----------------------------------------------------------------
     */

    @Test
    public void buildCurrentModel_createsAppenderRefModelWithCorrectRef() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        String expectedRef = "fileAppender";
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", expectedRef);
        SaxEventInterpretationContext ctx = createContext();

        // act
        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);

        // assert
        assertNotNull("The returned model must not be null", model);
        assertTrue("The model should be an instance of AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("The ref property must be set to the value from the attribute",
                     expectedRef, arm.getRef());
    }

    @Test
    public void buildCurrentModel_setsNullRefWhenAttributeIsMissing() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        AttributesImpl attrs = new AttributesImpl(); // no REF attribute
        SaxEventInterpretationContext ctx = createContext();

        // act
        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);

        // assert
        assertNotNull("The returned model must not be null", model);
        assertTrue("The model should be an instance of AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("When the ref attribute is missing, the model's ref should be null", arm.getRef());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPEWhenAttributesIsNull() {
        // arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createContext();

        // act – the method calls attrs.getValue(...), which should NPE
        action.callBuildCurrentModel(ctx, "appender-ref", null);
    }

    /**
     * -----------------------------------------------------------------
     *  Basic sanity checks for the public API inherited from BaseModelAction
     * -----------------------------------------------------------------
     *
     * The inherited {@code begin}, {@code body} and {@code end} methods are
     * exercised only to ensure they do not throw unexpected exceptions when
     * called with minimal, valid parameters.  The internal behaviour (model
     * stack handling) is part of BaseModelAction and is not verified here.
     */

    @Test
    public void beginDoesNotThrowWhenPreconditionsAreMet() throws Exception {
        // arrange
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "someAppender");
        SaxEventInterpretationContext ctx = createContext();

        // act & assert – just ensure no exception propagates
        action.begin(ctx, "appender-ref", attrs);
    }

    @Test
    public void bodyDoesNotThrowWhenCalledWithEmptyString() throws Exception {
        // arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createContext();

        // act & assert
        action.body(ctx, "");
    }

    @Test
    public void endDoesNotThrowWhenCalled() throws Exception {
        // arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createContext();

        // act & assert
        action.end(ctx, "appender-ref");
    }
}

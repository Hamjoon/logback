package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefAction}.
 *
 * The tests focus on the two overridden protected methods:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the prerequisite
 *       validation performed by {@link PreconditionValidator} behaves as
 *       expected for the presence/absence of the required {@code ref}
 *       attribute.</li>
 *   <li>{@code buildCurrentModel(...)} – ensures a correct {@link AppenderRefModel}
 *       instance is created and populated with the {@code ref} attribute value.</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a small concrete
 * subclass {@code TestableAppenderRefAction} is introduced that exposes them
 * as {@code public} wrappers. No mocking of library abstractions is performed;
 * only concrete classes are instantiated.  Mockito is used solely for the
 * {@link Context} and {@link SaxEventInterpreter} dependencies required by
 * {@link SaxEventInterpretationContext}.
 */
public class AppenderRefActionTest {

    /** Simple concrete subclass exposing the protected methods for testing. */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    private TestableAppenderRefAction action;
    private SaxEventInterpretationContext interpretationContext;

    @Before
    public void setUp() {
        // Context and interpreter are concrete classes; we mock them because their
        // internal behaviour is irrelevant for the methods under test.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        action = new TestableAppenderRefAction();
    }

    @After
    public void tearDown() {
        action = null;
        interpretationContext = null;
    }

    /** Helper to create an Attributes instance containing the REF attribute. */
    private Attributes attributesWithRef(String refValue) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", refValue);
        return attrs;
    }

    /** Helper to create an empty Attributes instance (no REF attribute). */
    private Attributes emptyAttributes() {
        return new AttributesImpl();
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for validPreconditions()                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrueWhenRefAttributePresent() {
        Attributes attrs = attributesWithRef("myAppender");
        boolean result = action.callValidPreconditions(interpretationContext, "appender-ref", attrs);
        assertTrue("Preconditions should be satisfied when 'ref' attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefAttributeMissing() {
        Attributes attrs = emptyAttributes();
        boolean result = action.callValidPreconditions(interpretationContext, "appender-ref", attrs);
        assertFalse("Preconditions should fail when 'ref' attribute is absent", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefAttributeEmpty() {
        Attributes attrs = attributesWithRef("");
        boolean result = action.callValidPreconditions(interpretationContext, "appender-ref", attrs);
        assertFalse("Preconditions should fail when 'ref' attribute is empty", result);
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for buildCurrentModel()                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_createsAppenderRefModelWithCorrectRef() {
        String expectedRef = "fileAppender";
        Attributes attrs = attributesWithRef(expectedRef);

        Model model = action.callBuildCurrentModel(interpretationContext, "appender-ref", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("Ref property must be set to the value from attributes",
                expectedRef, appenderRefModel.getRef());
    }

    @Test
    public void buildCurrentModel_setsNullRefWhenAttributeMissing() {
        Attributes attrs = emptyAttributes();

        Model model = action.callBuildCurrentModel(interpretationContext, "appender-ref", attrs);

        assertNotNull("Model should not be null even when attribute is missing", model);
        assertTrue("Model should be an AppenderRefModel", model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertNull("Ref should be null when the REF attribute is absent",
                appenderRefModel.getRef());
    }

    @Test
    public void buildCurrentModel_allowsRefWithSpecialCharacters() {
        String specialRef = "appender-ß-µ-🚀";
        Attributes attrs = attributesWithRef(specialRef);

        Model model = action.callBuildCurrentModel(interpretationContext, "appender-ref", attrs);
        assertTrue(model instanceof AppenderRefModel);
        assertEquals(specialRef, ((AppenderRefModel) model).getRef());
    }

    /* --------------------------------------------------------------------- */
    /*                     Defensive / error scenario tests                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() {
        // The implementation directly accesses the Attributes object, so a null
        // reference should result in NPE – this test documents that contract.
        action.callValidPreconditions(interpretationContext, "appender-ref", null);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPEWhenAttributesIsNull() {
        // Same reasoning as above for the model builder.
        action.callBuildCurrentModel(interpretationContext, "appender-ref", null);
    }
}

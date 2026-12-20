package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefAction}.
 *
 * The suite focuses on the two methods that {@code AppenderRefAction}
 * overrides from {@code BaseModelAction}:
 *
 * <ul>
 *   <li>{@link #validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link #buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * The tests purposefully avoid any mocking frameworks – they create
 * real instances of the required Logback classes and a tiny concrete
 * implementation of {@link Attributes} that is sufficient for the
 * tests.
 */
public class AppenderRefActionTest {

    private AppenderRefAction action;
    private SaxEventInterpretationContext ictx;

    /** Simple {@link Attributes} implementation used only for the tests. */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        void addAttribute(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            int i = 0;
            for (String qName : map.keySet()) {
                if (i == index) {
                    return qName;
                }
                i++;
            }
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            String qName = getQName(index);
            return qName != null ? map.get(qName) : null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /** Minimal concrete {@link Context} – the real Logback class has a default constructor. */
    private static class SimpleContext extends Context {
        // No additional behaviour required for the tests.
    }

    /** Minimal concrete {@link SaxEventInterpreter}. */
    private static class SimpleSaxEventInterpreter extends SaxEventInterpreter {
        // No additional behaviour required for the tests.
    }

    @Before
    public void setUp() {
        // Initialise a fresh action and a fresh interpretation context before each test.
        action = new AppenderRefAction();

        Context ctx = new SimpleContext();
        SaxEventInterpreter interpreter = new SimpleSaxEventInterpreter();
        ictx = new SaxEventInterpretationContext(ctx, interpreter);
    }

    /**
     * Helper that creates an {@link Attributes} instance containing a
     * single attribute {@code JoranConstants.REF_ATTRIBUTE}=value.
     */
    private Attributes attributesWithRef(String refValue) {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.addAttribute(JoranConstants.REF_ATTRIBUTE, refValue);
        return attrs;
    }

    /**
     * Helper that creates an {@link Attributes} instance with **no**
     * {@code REF_ATTRIBUTE} present.
     */
    private Attributes attributesWithoutRef() {
        return new SimpleAttributes(); // empty map
    }

    // -----------------------------------------------------------------
    // validPreconditions() tests
    // -----------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenRefAttributeIsPresent() {
        Attributes attrs = attributesWithRef("myAppender");
        boolean result = action.validPreconditions(ictx, "appender-ref", attrs);
        assertTrue("Preconditions should be satisfied when REF attribute exists", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenRefAttributeIsMissing() {
        Attributes attrs = attributesWithoutRef();
        boolean result = action.validPreconditions(ictx, "appender-ref", attrs);
        assertFalse("Preconditions should fail when REF attribute is absent", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenRefAttributeIsEmptyString() {
        Attributes attrs = attributesWithRef("");
        boolean result = action.validPreconditions(ictx, "appender-ref", attrs);
        // The validator treats an empty string as invalid (the real validator checks for non‑null && non‑empty).
        assertFalse("Preconditions should fail when REF attribute is empty", result);
    }

    // -----------------------------------------------------------------
    // buildCurrentModel() tests
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldCreateAppenderRefModel_WithCorrectRef() {
        Attributes attrs = attributesWithRef("FILE_APPENDER");
        Model model = action.buildCurrentModel(ictx, "appender-ref", attrs);

        assertNotNull("Returned model must not be null", model);
        assertTrue("Returned model must be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("The ref stored in the model must match the attribute value",
                "FILE_APPENDER", appenderRefModel.getRef());
    }

    @Test
    public void buildCurrentModel_ShouldCreateAppenderRefModel_WithNullRef_WhenAttributeMissing() {
        Attributes attrs = attributesWithoutRef();
        Model model = action.buildCurrentModel(ictx, "appender-ref", attrs);

        assertNotNull("Returned model must not be null", model);
        assertTrue("Returned model must be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertNull("When REF attribute is missing, the model's ref should be null",
                appenderRefModel.getRef());
    }

    @Test
    public void buildCurrentModel_ShouldNotAlterContextStack() {
        // The BaseModelAction implementation pushes the model onto the stack
        // in its begin() method, not in buildCurrentModel(). Therefore after
        // directly invoking buildCurrentModel() the stack must stay empty.
        assertTrue("Stack must be empty before the call", ictx.isModelStackEmpty());

        Attributes attrs = attributesWithRef("someRef");
        action.buildCurrentModel(ictx, "appender-ref", attrs);

        assertTrue("Stack must remain empty after buildCurrentModel()", ictx.isModelStackEmpty());
    }

    // -----------------------------------------------------------------
    // Integration test: begin() respects preconditions and pushes model
    // -----------------------------------------------------------------

    @Test
    public void begin_ShouldPushModel_WhenPreconditionsPass() throws Exception {
        Attributes attrs = attributesWithRef("validRef");

        // Call begin – this method is defined in BaseModelAction and should:
        //   1. evaluate preconditions,
        //   2. build the model,
        //   3. push it onto the context stack.
        action.begin(ictx, "appender-ref", attrs);

        assertFalse("Stack must contain a model after successful begin()", ictx.isModelStackEmpty());

        Model top = ictx.peekModel();
        assertTrue("Top of stack must be an AppenderRefModel", top instanceof AppenderRefModel);
        assertEquals("Ref stored in the pushed model must match the attribute",
                "validRef", ((AppenderRefModel) top).getRef());
    }

    @Test
    public void begin_ShouldNotPushModel_WhenPreconditionsFail() throws Exception {
        Attributes attrs = attributesWithoutRef(); // missing REF attribute -> preconditions fail

        action.begin(ictx, "appender-ref", attrs);

        assertTrue("Stack must stay empty when preconditions are not satisfied", ictx.isModelStackEmpty());
    }
}

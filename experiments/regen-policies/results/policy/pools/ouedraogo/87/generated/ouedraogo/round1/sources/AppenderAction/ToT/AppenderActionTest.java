package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /**
     * Simple {@link Attributes} implementation that stores a map of attribute
     * name → value. Only the methods needed by {@link AppenderAction} are
     * meaningfully implemented; the rest return sensible defaults.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        SimpleAttributes put(String qName, String value) {
            map.put(qName, value);
            return this;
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
            return qName == null ? null : map.get(qName);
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

    /**
     * A thin wrapper that makes the protected methods of {@link AppenderAction}
     * publicly accessible for unit testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    /** Helper to create a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext newContext() {
        // Both Context and SaxEventInterpreter are not needed for the logic we test.
        return new SaxEventInterpretationContext((Context) null, (SaxEventInterpreter) null);
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent() {
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender")
                .put(Action.NAME_ATTRIBUTE, "CONSOLE");

        boolean result = action.exposeValidPreconditions(newContext(), "appender", attrs);
        assertTrue("Preconditions should be valid when both class and name attributes are present", result);
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() {
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                // CLASS_ATTRIBUTE omitted on purpose
                .put(Action.NAME_ATTRIBUTE, "CONSOLE");

        boolean result = action.exposeValidPreconditions(newContext(), "appender", attrs);
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() {
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
                // NAME_ATTRIBUTE omitted

        boolean result = action.exposeValidPreconditions(newContext(), "appender", attrs);
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_SetsAttributesCorrectly() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.FileAppender")
                .put(Action.NAME_ATTRIBUTE, "FILE");

        Model model = action.exposeBuildCurrentModel(newContext(), "appender", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);

        // Use reflection to verify that the className and name fields were set.
        Field classNameField = model.getClass().getSuperclass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertEquals("FileAppender class name must be stored", "ch.qos.logback.core.FileAppender", classNameValue);

        Field nameField = model.getClass().getSuperclass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        Object nameValue = nameField.get(model);
        assertEquals("Appender name must be stored", "FILE", nameValue);
    }

    @Test
    public void testBuildCurrentModel_NullAttributeValues() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, null)
                .put(Action.NAME_ATTRIBUTE, null);

        Model model = action.exposeBuildCurrentModel(newContext(), "appender", attrs);
        assertNotNull("Model must be created even when attribute values are null", model);
        assertTrue("Model should be an AppenderModel", model instanceof AppenderModel);

        // Verify that the fields are indeed null.
        Field classNameField = model.getClass().getSuperclass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        assertNull("className field should be null when attribute value is null", classNameField.get(model));

        Field nameField = model.getClass().getSuperclass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("name field should be null when attribute value is null", nameField.get(model));
    }

    @Test
    public void testBeginPushesModelWhenPreconditionsValid() throws ActionException {
        // This test checks the integration of validPreconditions + buildCurrentModel via BaseModelAction.begin().
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender")
                .put(Action.NAME_ATTRIBUTE, "CONSOLE");

        SaxEventInterpretationContext ic = newContext();

        // invoke the public begin method defined in BaseModelAction
        action.begin(ic, "appender", attrs);

        // After a successful begin, the model stack must contain the created AppenderModel.
        assertFalse("Model stack should not be empty after a successful begin", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue("Top model on the stack must be an AppenderModel", top instanceof AppenderModel);
    }

    @Test(expected = ActionException.class)
    public void testBeginThrowsWhenPreconditionsInvalid() throws ActionException {
        // When preconditions are not met, BaseModelAction.begin is expected to throw ActionException.
        TestableAppenderAction action = new TestableAppenderAction();
        SimpleAttributes attrs = new SimpleAttributes()
                // No CLASS_ATTRIBUTE nor NAME_ATTRIBUTE
                .put("irrelevant", "value");

        SaxEventInterpretationContext ic = newContext();

        // This should raise an ActionException because the validator will mark the preconditions as invalid.
        action.begin(ic, "appender", attrs);
    }
}

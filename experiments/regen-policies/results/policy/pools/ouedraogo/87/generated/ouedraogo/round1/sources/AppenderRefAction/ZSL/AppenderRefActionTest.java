package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderRefActionTest {

    /**
     * Simple {@link Attributes} implementation that stores a map of qualified
     * names to values. Only the methods required by {@link AppenderRefAction}
     * are fully implemented; the rest return default values.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        public SimpleAttributes put(String qName, String value) {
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
     * A concrete subclass that exposes the protected methods of
     * {@link AppenderRefAction} for testing.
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
     * Both {@code Context} and {@code SaxEventInterpreter} are passed as {@code null}
     * because the tests exercised do not depend on them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenRefAttributePresent() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(JoranConstants.REF_ATTRIBUTE, "myAppender");

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertTrue("validPreconditions should be true when ref attribute is present", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenRefAttributeMissing() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes(); // No REF attribute

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertFalse("validPreconditions should be false when ref attribute is missing", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenRefAttributeEmpty() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(JoranConstants.REF_ATTRIBUTE, "   "); // blank value

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertFalse("validPreconditions should be false when ref attribute is blank", result);
    }

    @Test
    public void buildCurrentModelCreatesAppenderRefModelWithCorrectRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedRef = "fileAppender";
        SimpleAttributes attrs = new SimpleAttributes()
                .put(JoranConstants.REF_ATTRIBUTE, expectedRef);

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("AppenderRefModel should contain the ref value from attributes",
                expectedRef, appenderRefModel.getRef());
    }

    @Test
    public void buildCurrentModelHandlesNullRefGracefully() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes(); // no REF attribute

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertNotNull("Model must not be null even when ref attribute is missing", model);
        assertTrue("Model should still be an AppenderRefModel", model instanceof AppenderRefModel);

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertNull("AppenderRefModel.getRef() should be null when attribute is missing",
                appenderRefModel.getRef());
    }
}

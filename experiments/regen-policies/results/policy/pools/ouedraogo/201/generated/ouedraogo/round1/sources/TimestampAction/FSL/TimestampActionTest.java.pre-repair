package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores attribute name/value pairs
     * in a {@link Map}. Only the methods used by {@link TimestampAction} are implemented.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        SimpleAttributes put(String name, String value) {
            map.put(name, value);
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
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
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

    // ----------------------------------------------------------------------
    // Helper to create a dummy SaxEventInterpretationContext.
    // The constructor permits null values for Context and SaxEventInterpreter,
    // because the methods we test do not touch the context.
    // ----------------------------------------------------------------------
    private SaxEventInterpretationContext dummyContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    // ----------------------------------------------------------------------
    // validPreconditions tests
    // ----------------------------------------------------------------------
    @Test
    public void validPreconditions_returnsTrueWhenKeyAndDatePatternPresent() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "myKey")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertTrue("Preconditions should be valid when both attributes are non‑empty", result);
    }

    @Test
    public void validPreconditions_failsWhenKeyMissing() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the key attribute is missing", result);
    }

    @Test
    public void validPreconditions_failsWhenKeyIsBlank() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "   ")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the key attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_failsWhenDatePatternMissing() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "myKey");

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the datePattern attribute is missing", result);
    }

    @Test
    public void validPreconditions_failsWhenDatePatternIsBlank() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "myKey")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "   ");

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the datePattern attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_failsWhenBothAttributesMissing() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes(); // empty

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when both required attributes are absent", result);
    }

    // ----------------------------------------------------------------------
    // buildCurrentModel tests
    // ----------------------------------------------------------------------
    @Test
    public void buildCurrentModel_populatesAllFieldsCorrectly() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "log.time")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss")
                .put(TimestampAction.TIME_REFERENCE_ATTRIBUTE, "start")
                .put(Action.SCOPE_ATTRIBUTE, "context");

        TimestampModel model = (TimestampModel) action.buildCurrentModel(dummyContext(),
                "timestamp", attrs);

        assertNotNull("Model must not be null", model);
        assertEquals("log.time", model.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", model.getDatePattern());
        assertEquals("start", model.getTimeReference());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_handlesMissingOptionalAttributes() {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "only.key")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "HH:mm");

        TimestampModel model = (TimestampModel) action.buildCurrentModel(dummyContext(),
                "timestamp", attrs);

        assertNotNull("Model must not be null", model);
        assertEquals("only.key", model.getKey());
        assertEquals("HH:mm", model.getDatePattern());

        // Optional attributes not supplied should result in null values
        assertNull("timeReference should be null when not supplied", model.getTimeReference());
        assertNull("scopeStr should be null when not supplied", model.getScopeStr());
    }

    // ----------------------------------------------------------------------
    // Integration‑style test that runs the whole begin() flow.
    // It verifies that when preconditions succeed the model is pushed onto the
    // interpretation context's model stack.
    // ----------------------------------------------------------------------
    @Test
    public void begin_pushesTimestampModelWhenPreconditionsPass() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "myKey")
                .put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy");

        SaxEventInterpretationContext ctx = dummyContext();

        // The begin() method is defined in BaseModelAction. It first checks
        // preconditions, then builds the model and pushes it onto the stack.
        action.begin(ctx, "timestamp", attrs);

        assertFalse("Model stack must not be empty after a successful begin()", ctx.isModelStackEmpty());

        // The top model should be a TimestampModel with the expected values.
        TimestampModel top = (TimestampModel) ctx.peekModel();
        assertEquals("myKey", top.getKey());
        assertEquals("yyyy", top.getDatePattern());
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        TimestampAction action = new TimestampAction();

        // Missing required datePattern attribute → preconditions fail.
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.KEY_ATTRIBUTE, "myKey");

        SaxEventInterpretationContext ctx = dummyContext();

        action.begin(ctx, "timestamp", attrs);

        assertTrue("Model stack must stay empty when preconditions are not met", ctx.isModelStackEmpty());
    }
}

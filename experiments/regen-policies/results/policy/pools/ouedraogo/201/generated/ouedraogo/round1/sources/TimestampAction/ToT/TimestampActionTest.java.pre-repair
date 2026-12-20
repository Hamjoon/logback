package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampActionTest {

    /**
     * Minimal {@link Attributes} implementation backed by a {@link Map}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void put(String qName, String value) {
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
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return map.get(getQName(index));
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

    /**
     * A {@link TimestampAction} that records the last error message
     * passed to {@link #addError(String)} so that the test can assert on it.
     */
    private static class RecordingTimestampAction extends TimestampAction {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            super.addError(msg);
            lastErrorMessage = msg;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    @Test
    public void validPreconditions_whenAllRequiredAttributesPresent_returnsTrue() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.KEY_ATTRIBUTE, "myKey");
        attrs.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        RecordingTimestampAction action = new RecordingTimestampAction();
        boolean result = action.validPreconditions(null, "timestamp", attrs);

        assertTrue("Preconditions should be satisfied", result);
        assertNull("No error should be recorded", action.getLastErrorMessage());
    }

    @Test
    public void validPreconditions_whenKeyMissing_returnsFalseAndRecordsError() {
        SimpleAttributes attrs = new SimpleAttributes();
        // key omitted
        attrs.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        RecordingTimestampAction action = new RecordingTimestampAction();
        boolean result = action.validPreconditions(null, "timestamp", attrs);

        assertFalse("Preconditions should fail when key is missing", result);
        assertNotNull("An error message should be recorded", action.getLastErrorMessage());
        assertTrue("Error message should mention the missing key attribute",
                action.getLastErrorMessage().contains(Action.KEY_ATTRIBUTE));
    }

    @Test
    public void validPreconditions_whenDatePatternMissing_returnsFalseAndRecordsError() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.KEY_ATTRIBUTE, "myKey");
        // datePattern omitted

        RecordingTimestampAction action = new RecordingTimestampAction();
        boolean result = action.validPreconditions(null, "timestamp", attrs);

        assertFalse("Preconditions should fail when datePattern is missing", result);
        assertNotNull("An error message should be recorded", action.getLastErrorMessage());
        assertTrue("Error message should mention the missing datePattern attribute",
                action.getLastErrorMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }

    @Test
    public void validPreconditions_whenKeyIsOnlySpaces_returnsFalse() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.KEY_ATTRIBUTE, "   "); // only spaces
        attrs.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        RecordingTimestampAction action = new RecordingTimestampAction();
        boolean result = action.validPreconditions(null, "timestamp", attrs);

        assertFalse("Preconditions should fail when key consists solely of spaces", result);
        assertNotNull("Error should be recorded for blank key", action.getLastErrorMessage());
    }

    @Test
    public void buildCurrentModel_populatesAllFieldsCorrectly() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.KEY_ATTRIBUTE, "myKey");
        attrs.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        attrs.put(TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now");
        attrs.put(Action.SCOPE_ATTRIBUTE, "context");

        TimestampAction action = new TimestampAction();
        // The interpretationContext is not used inside the method, so we can pass null.
        TimestampModel model = (TimestampModel) action.buildCurrentModel(null, "timestamp", attrs);

        assertEquals("myKey", model.getKey());
        assertEquals("yyyy-MM-dd", model.getDatePattern());
        assertEquals("now", model.getTimeReference());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_missingOptionalAttributes_resultsInNullValues() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.KEY_ATTRIBUTE, "onlyKey");
        attrs.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        // optional TIME_REFERENCE_ATTRIBUTE and SCOPE_ATTRIBUTE are omitted

        TimestampAction action = new TimestampAction();
        TimestampModel model = (TimestampModel) action.buildCurrentModel(null, "timestamp", attrs);

        assertEquals("onlyKey", model.getKey());
        assertEquals("yyyy-MM-dd", model.getDatePattern());
        assertNull("timeReference should be null when not supplied", model.getTimeReference());
        assertNull("scopeStr should be null when not supplied", model.getScopeStr());
    }
}

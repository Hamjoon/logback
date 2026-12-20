package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampActionTest {

    /**
     * A concrete subclass that exposes the protected methods we want to test
     * and captures error messages added via {@link ContextAwareBase#addError(String)}.
     */
    private static class TestableTimestampAction extends TimestampAction {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            // capture the message instead of delegating to the real StatusManager
            errorMessages.add(msg);
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                             String name,
                                             AttributesImpl attrs) {
            return this.validPreconditions(ctx, name, attrs);
        }

        public TimestampModel callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                                    String name,
                                                    AttributesImpl attrs) {
            return (TimestampModel) this.buildCurrentModel(ctx, name, attrs);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    private static final String ELEMENT_NAME = "timestamp";

    /* --------------------------------------------------------------------- *
     *  Tests for validPreconditions()
     * --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_ShouldReturnTrueWhenKeyAndDatePatternArePresent() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertTrue("Preconditions should be satisfied", result);
        assertThat("No error messages should be recorded", action.getErrorMessages(), empty());
    }

    @Test
    public void validPreconditions_ShouldReturnFalseWhenKeyIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        // key attribute omitted
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertFalse("Preconditions must fail when key is missing", result);
        assertThat("One error message expected for missing key",
                action.getErrorMessages(),
                contains("Attribute named [" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    public void validPreconditions_ShouldReturnFalseWhenKeyIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "   "); // blank spaces
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertFalse("Preconditions must fail when key is blank", result);
        assertThat("Error for blank key", action.getErrorMessages(),
                contains("Attribute named [" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    public void validPreconditions_ShouldReturnFalseWhenDatePatternIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "myKey");
        // datePattern omitted

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertFalse("Preconditions must fail when datePattern is missing", result);
        assertThat("Error for missing datePattern",
                action.getErrorMessages(),
                contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    public void validPreconditions_ShouldReturnFalseWhenDatePatternIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "   "); // blank

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertFalse("Preconditions must fail when datePattern is blank", result);
        assertThat("Error for blank datePattern",
                action.getErrorMessages(),
                contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    public void validPreconditions_ShouldReportBothMissingAttributes() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        boolean result = action.callValidPreconditions(null, ELEMENT_NAME, attrs);

        assertFalse("Preconditions must fail when both attributes are missing", result);
        assertThat("Two error messages expected (key and datePattern)",
                action.getErrorMessages(),
                containsInAnyOrder(
                        "Attribute named [" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty",
                        "Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"
                ));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for buildCurrentModel()
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_ShouldPopulateAllFieldsWhenProvided() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "log.timestamp");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy/MM/dd HH:mm:ss");
        attrs.addAttribute("", "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CDATA", "now");
        attrs.addAttribute("", "", TimestampAction.SCOPE_ATTRIBUTE, "CDATA", "context");

        TimestampModel model = action.callBuildCurrentModel(null, ELEMENT_NAME, attrs);

        assertNotNull("Model must not be null", model);
        assertEquals("Key must be set", "log.timestamp", model.getKey());
        assertEquals("Date pattern must be set", "yyyy/MM/dd HH:mm:ss", model.getDatePattern());
        assertEquals("Time reference must be set", "now", model.getTimeReference());
        assertEquals("Scope must be set", "context", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_ShouldHandleMissingOptionalAttributesGracefully() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "onlyKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "dd-MM-yyyy");
        // TIME_REFERENCE_ATTRIBUTE and SCOPE_ATTRIBUTE are omitted

        TimestampModel model = action.callBuildCurrentModel(null, ELEMENT_NAME, attrs);

        assertNotNull("Model must not be null", model);
        assertEquals("Key must be set", "onlyKey", model.getKey());
        assertEquals("Date pattern must be set", "dd-MM-yyyy", model.getDatePattern());
        assertNull("Time reference should be null when omitted", model.getTimeReference());
        assertNull("Scope should be null when omitted", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_ShouldReturnInstanceOfTimestampModel() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.KEY_ATTRIBUTE, "CDATA", "k");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "p");

        TimestampModel model = action.callBuildCurrentModel(null, ELEMENT_NAME, attrs);

        assertTrue("Returned model must be an instance of TimestampModel",
                model instanceof TimestampModel);
    }
}

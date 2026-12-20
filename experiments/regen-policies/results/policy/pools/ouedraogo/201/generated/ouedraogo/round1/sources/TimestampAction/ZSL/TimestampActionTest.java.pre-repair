package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TimestampAction}.
 *
 * <p>
 * The class under test contains two protected methods:
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 * To test them we create a small concrete subclass that simply exposes these
 * methods as {@code public}.  No mocking of Logback classes is performed – only
 * real instances supplied by the public API are used.
 * </p>
 */
public class TimestampActionTest {

    /**
     * Small concrete subclass exposing the protected methods of {@link TimestampAction}
     * for testing purposes.
     */
    private static class TestableTimestampAction extends TimestampAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            // The original method is protected; we simply delegate.
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} with the minimal
     * required constructor arguments (both can be {@code null} for the purpose of
     * these tests because the methods under test do not use the context).
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper to create an {@link AttributesImpl} populated with the supplied
     * key/value pairs.  The {@code name} argument is the XML element name – it
     * is not used by the action but is required by the method signatures.
     */
    private AttributesImpl attributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String attrName = nameValuePairs[i];
            String attrValue = nameValuePairs[i + 1];
            attrs.addAttribute("", "", attrName, "CDATA", attrValue);
        }
        return attrs;
    }

    /* ------------------------------------------------------------
     *  Tests for validPreconditions
     * ------------------------------------------------------------ */

    @Test
    public void validPreconditions_ReturnsFalse_WhenKeyIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // Only datePattern is supplied – key is missing.
        AttributesImpl attrs = attributes(
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("Preconditions should be false when key attribute is missing", result);
    }

    @Test
    public void validPreconditions_ReturnsFalse_WhenDatePatternIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // Only key is supplied – datePattern is missing.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey"
        );

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("Preconditions should be false when datePattern attribute is missing", result);
    }

    @Test
    public void validPreconditions_ReturnsFalse_WhenKeyIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // key is a string containing only spaces.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "   ",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("Preconditions should be false when key attribute is blank", result);
    }

    @Test
    public void validPreconditions_ReturnsFalse_WhenDatePatternIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // datePattern is a string containing only spaces.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "   "
        );

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("Preconditions should be false when datePattern attribute is blank", result);
    }

    @Test
    public void validPreconditions_ReturnsTrue_WhenRequiredAttributesArePresent() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // Both required attributes are non‑empty.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertTrue("Preconditions should be true when required attributes are present and non‑blank", result);
    }

    /* ------------------------------------------------------------
     *  Tests for buildCurrentModel
     * ------------------------------------------------------------ */

    @Test
    public void buildCurrentModel_PopulatesAllFields_WhenAllAttributesPresent() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        Model model = action.callBuildCurrentModel(ctx, "timestamp", attrs);
        assertTrue("Returned model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("now", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_LeavesOptionalFieldsNull_WhenAttributesMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // Only the required attributes are supplied.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "onlyKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        Model model = action.callBuildCurrentModel(ctx, "timestamp", attrs);
        assertTrue("Returned model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("onlyKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());
        // Optional attributes were not set – they should be null.
        assertNull(tsModel.getTimeReference());
        assertNull(tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_DoesNotThrowWhenAttributesContainEmptyStrings() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = createContext();

        // Empty strings are legal values for optional attributes – they should be stored as empty strings.
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "k",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "p",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "",
                Action.SCOPE_ATTRIBUTE, ""
        );

        Model model = action.callBuildCurrentModel(ctx, "timestamp", attrs);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("k", tsModel.getKey());
        assertEquals("p", tsModel.getDatePattern());
        assertEquals("", tsModel.getTimeReference());
        assertEquals("", tsModel.getScopeStr());
    }
}

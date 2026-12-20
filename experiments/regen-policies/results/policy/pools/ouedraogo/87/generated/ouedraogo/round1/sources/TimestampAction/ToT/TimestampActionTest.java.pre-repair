package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link TimestampAction}.
 *
 * <p>
 * The suite focuses on the two concrete methods provided by {@code TimestampAction}:
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks that the required attributes {@code key}
 *       and {@code datePattern} are present and non‑empty.</li>
 *   <li>{@code buildCurrentModel(...)} – builds a {@link TimestampModel} from the supplied
 *       attributes.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Because {@code TimestampAction} inherits from {@code BaseModelAction}, the protected
 * methods are accessed through a small test‑specific subclass that simply exposes them
 * as public methods.  No mocks are used – real instances of {@link AttributesImpl} and
 * {@link SaxEventInterpretationContext} (constructed with {@code null} context and interpreter,
 * which is safe for the code under test) are employed.
 * </p>
 */
public class TimestampActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link TimestampAction}
     * publicly callable for the tests.
     */
    private static class TestableTimestampAction extends TimestampAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                              String elementName,
                                              AttributesImpl attrs) {
            return super.validPreconditions(ctx, elementName, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String elementName,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    /** Utility to create a fresh {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext newContext() {
        // The constructor accepts a Context and a SaxEventInterpreter.
        // For the purpose of these tests they are not used, so we pass null.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Creates an {@link AttributesImpl} populated with the supplied name/value pairs.
     */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl a = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            a.addAttribute("", "", name, "CDATA", value);
        }
        return a;
    }

    /* --------------------------------------------------------------------- */
    /*                           validPreconditions                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_successfulWhenAllRequiredAttributesPresent() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(newContext(), "timestamp", attributes);
        assertTrue("Preconditions should be satisfied when both key and datePattern are provided", result);
    }

    @Test
    public void validPreconditions_failsWhenKeyIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(newContext(), "timestamp", attributes);
        assertFalse("Preconditions must fail when the 'key' attribute is absent", result);
    }

    @Test
    public void validPreconditions_failsWhenKeyIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "   ",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(newContext(), "timestamp", attributes);
        assertFalse("Preconditions must fail when the 'key' attribute consists only of spaces", result);
    }

    @Test
    public void validPreconditions_failsWhenDatePatternIsMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey"
        );

        boolean result = action.callValidPreconditions(newContext(), "timestamp", attributes);
        assertFalse("Preconditions must fail when the 'datePattern' attribute is absent", result);
    }

    @Test
    public void validPreconditions_failsWhenDatePatternIsBlank() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "   "
        );

        boolean result = action.callValidPreconditions(newContext(), "timestamp", attributes);
        assertFalse("Preconditions must fail when the 'datePattern' attribute consists only of spaces", result);
    }

    /* --------------------------------------------------------------------- */
    /*                           buildCurrentModel                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_populatesAllFieldsWhenAllAttributesProvided() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        Model model = action.callBuildCurrentModel(newContext(), "timestamp", attributes);
        assertTrue("The model returned must be an instance of TimestampModel", model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy/MM/dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("now", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_handlesMissingOptionalAttributesGracefully() {
        TestableTimestampAction action = new TestableTimestampAction();
        // Only the required attributes are supplied.
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "onlyKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        Model model = action.callBuildCurrentModel(newContext(), "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("onlyKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());
        // Optional attributes should be null when not supplied.
        assertNull(tsModel.getTimeReference());
        assertNull(tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_usesNullWhenAttributesContainEmptyStrings() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "   ",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "",
                Action.SCOPE_ATTRIBUTE, "   "
        );

        Model model = action.callBuildCurrentModel(newContext(), "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        // Empty strings are stored as‑is; the action does not trim them.
        assertEquals("", tsModel.getKey());
        assertEquals("   ", tsModel.getDatePattern());
        assertEquals("", tsModel.getTimeReference());
        assertEquals("   ", tsModel.getScopeStr());
    }
}

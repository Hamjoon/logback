package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimestampActionTest {

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with
     * {@code null} {@link ch.qos.logback.core.Context} and
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  The
     * {@code TimestampAction} methods under test do not touch the context,
     * therefore a fully‑initialised context is unnecessary.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that builds an {@link Attributes} instance containing the
     * supplied key/value pairs.  The attribute names are taken from the
     * constants defined in {@link Action} and {@link TimestampAction}.
     */
    private Attributes buildAttributes(String key, String datePattern,
                                       String timeReference, String scope) {
        AttributesImpl attrs = new AttributesImpl();

        if (key != null) {
            attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", key);
        }
        if (datePattern != null) {
            attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", datePattern);
        }
        if (timeReference != null) {
            attrs.addAttribute("", "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CDATA", timeReference);
        }
        if (scope != null) {
            attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scope);
        }
        return attrs;
    }

    /**
     * Invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(TimestampAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = TimestampAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(TimestampAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method m = TimestampAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    @Test
    public void validPreconditionsSucceedsWhenAllRequiredAttributesPresent() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = buildAttributes("myKey", "yyyy-MM-dd HH:mm:ss", null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertTrue("validPreconditions should return true when both 'key' and 'datePattern' are supplied", result);
    }

    @Test
    public void validPreconditionsFailsWhenKeyIsMissing() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // key omitted, datePattern present
        Attributes attrs = buildAttributes(null, "yyyy-MM-dd", null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'key' attribute is missing", result);
    }

    @Test
    public void validPreconditionsFailsWhenKeyIsEmpty() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // key present but empty string
        Attributes attrs = buildAttributes("", "yyyy-MM-dd", null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'key' attribute is empty", result);
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternIsMissing() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // datePattern omitted, key present
        Attributes attrs = buildAttributes("myKey", null, null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'datePattern' attribute is missing", result);
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternIsEmpty() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // datePattern present but empty string
        Attributes attrs = buildAttributes("myKey", "", null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'datePattern' attribute is empty", result);
    }

    @Test
    public void validPreconditionsFailsWhenBothRequiredAttributesAreMissing() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // neither key nor datePattern present
        Attributes attrs = buildAttributes(null, null, null, null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when both required attributes are missing", result);
    }

    @Test
    public void buildCurrentModelPopulatesAllAttributesCorrectly() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = buildAttributes(
                "myKey",
                "yyyy/MM/dd HH:mm:ss",
                "someReference",
                "context");

        Model model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);
        assertNotNull("buildCurrentModel must return a non‑null model", model);
        assertTrue("Returned model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Key should be set from attribute", "myKey", tsModel.getKey());
        assertEquals("Date pattern should be set from attribute", "yyyy/MM/dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("Time reference should be set from attribute", "someReference", tsModel.getTimeReference());
        assertEquals("Scope string should be set from attribute", "context", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModelHandlesMissingOptionalAttributesGracefully() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Only required attributes are supplied
        Attributes attrs = buildAttributes("onlyKey", "yyyy-MM-dd", null, null);

        Model model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);
        assertNotNull("Model must not be null when only required attributes are present", model);
        assertTrue("Model should be a TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Key must be set correctly", "onlyKey", tsModel.getKey());
        assertEquals("Date pattern must be set correctly", "yyyy-MM-dd", tsModel.getDatePattern());
        assertNull("Optional timeReference should be null when not supplied", tsModel.getTimeReference());
        assertNull("Optional scopeStr should be null when not supplied", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModelDoesNotAlterInputAttributes() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = buildAttributes("k", "p", "t", "s");

        // Capture attribute values before the call
        String keyBefore = attrs.getValue(Action.KEY_ATTRIBUTE);
        String patternBefore = attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE);
        String timeRefBefore = attrs.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE);
        String scopeBefore = attrs.getValue(Action.SCOPE_ATTRIBUTE);

        // Build model
        Model model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);
        assertNotNull(model);

        // Verify that the original Attributes object is unchanged
        assertEquals("Attributes key must remain unchanged", keyBefore, attrs.getValue(Action.KEY_ATTRIBUTE));
        assertEquals("Attributes datePattern must remain unchanged", patternBefore,
                attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE));
        assertEquals("Attributes timeReference must remain unchanged", timeRefBefore,
                attrs.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE));
        assertEquals("Attributes scope must remain unchanged", scopeBefore,
                attrs.getValue(Action.SCOPE_ATTRIBUTE));
    }
}

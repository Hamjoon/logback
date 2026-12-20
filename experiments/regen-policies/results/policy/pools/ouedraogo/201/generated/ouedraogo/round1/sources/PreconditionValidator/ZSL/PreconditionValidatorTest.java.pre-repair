package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PreconditionValidatorTest {

    // -----------------------------------------------------------------------
    // Minimal dummy implementations required to instantiate PreconditionValidator
    // -----------------------------------------------------------------------

    /** A no‑op {@link StatusManager}. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void clear() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public void add(Status status, int i, int j) {}
    }

    /** A minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class DummyContext implements Context {
        private final StatusManager sm = new DummyStatusManager();

        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return sm; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** A dummy {@link SaxEventInterpreter}. The real class is abstract; we provide an empty concrete subclass. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        // No additional behaviour required for the tests.
    }

    /** Helper to create a ready‑to‑use {@link SaxEventInterpretationContext}. */
    private static SaxEventInterpretationContext createSEIC() {
        Context ctx = new DummyContext();
        SaxEventInterpreter interpreter = new DummySaxEventInterpreter();
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Simple {@link ContextAware} implementation used as the origin for the validator. */
    private static class DummyContextAware implements ContextAware {
        private final Context ctx = new DummyContext();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return ctx; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    @Test
    public void testValidateZeroAttributes_NullAttributes() {
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "testTag",
                null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_EmptyAttributes() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "emptyTag",
                attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_NonZeroAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "nonZeroTag",
                attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator must become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_MissingAttribute() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "missingAttrTag",
                attrs);
        validator.validateGivenAttribute("someAttribute");
        assertFalse("Validator must be invalid when required attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_EmptyAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", "   "); // spaces only
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "emptyAttrTag",
                attrs);
        validator.validateGivenAttribute("empty");
        assertFalse("Validator must be invalid when attribute value is blank", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_PresentAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "presentAttrTag",
                attrs);
        validator.validateGivenAttribute("present");
        assertTrue("Validator must stay valid when attribute is present with a non‑blank value", validator.isValid());
    }

    @Test
    public void testSpecificAttributeValidators_DelegateToValidateGivenAttribute() {
        // Build attributes that contain only the "class" attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");

        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "delegateTag",
                attrs);

        // class attribute present -> valid
        validator.validateClassAttribute();
        assertTrue("Class attribute present should keep validator valid", validator.isValid());

        // name attribute missing -> invalid
        validator.validateNameAttribute();
        assertFalse("Missing name attribute should make validator invalid", validator.isValid());
    }

    @Test
    public void testValidateValueAndRefAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "someRef");

        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "valueRefTag",
                attrs);

        validator.validateValueAttribute()
                 .validateRefAttribute();

        assertTrue("Both value and ref attributes are present, validator must be valid", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_VariousInputs() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "nullAttr", "nullAttr", "CDATA", null);
        attrs.addAttribute("", "emptyAttr", "emptyAttr", "CDATA", "");
        attrs.addAttribute("", "spaceAttr", "spaceAttr", "CDATA", "   ");
        attrs.addAttribute("", "validAttr", "validAttr", "CDATA", "nonEmpty");

        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "invalidCheckTag",
                attrs);

        assertTrue("Null value should be considered invalid", validator.isInvalidAttribute("nullAttr"));
        assertTrue("Empty string should be considered invalid", validator.isInvalidAttribute("emptyAttr"));
        assertTrue("String with only spaces should be considered invalid", validator.isInvalidAttribute("spaceAttr"));
        assertFalse("Non‑empty value should be considered valid", validator.isInvalidAttribute("validAttr"));
    }

    @Test
    public void testGetLocationSuffixContainsTag() {
        SaxEventInterpretationContext seic = createSEIC();
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                seic,
                "locationTag",
                null);
        String suffix = validator.getLocationSuffix();
        assertThat("Location suffix must contain the element tag", suffix, containsString("locationTag"));
        // The exact line number depends on Action.getLineNumber implementation; we only assert that the suffix is not empty.
        assertFalse("Location suffix should not be empty", suffix.trim().isEmpty());
    }

    @Test
    public void testMethodChainingReturnsSameInstance() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        PreconditionValidator validator = new PreconditionValidator(
                new DummyContextAware(),
                createSEIC(),
                "chainTag",
                attrs);

        PreconditionValidator returned = validator.validateZeroAttributes()
                                                   .validateGivenAttribute("attr")
                                                   .validateClassAttribute()
                                                   .generic("attr"); // deprecated path

        assertSame("All validation methods must return the same PreconditionValidator instance",
                validator, returned);
    }
}

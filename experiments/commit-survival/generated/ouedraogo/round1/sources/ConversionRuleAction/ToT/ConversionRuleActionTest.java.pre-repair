package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementations required for the test.
     *  ----------------------------------------------------------------- */

    /** Simple {@link Context} implementation that stores objects in a map
     *  and provides a no‑op {@link StatusManager}. */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            @Override public void add(Status status) { /* no‑op */ }
        };

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public List<Status> getStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void reset() { /* no‑op */ }

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining Context methods are irrelevant for this test and are left empty.
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContextName(String contextName) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void putObject(String key, Object value, boolean override) {}
        @Override public boolean containsKey(String key) { return objectMap.containsKey(key); }
    }

    /** Subclass of {@link SaxEventInterpretationContext} that captures
     *  error messages added via {@code addError}. */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {

        private final List<String> errorMessages = new ArrayList<>();

        public TestInterpretationContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Subclass of {@link ConversionRuleAction} that records the last
     *  message passed to {@code addError} and {@code addInfo}. */
    private static class TestConversionRuleAction extends ConversionRuleAction {
        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> infoMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
            super.addInfo(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }

        public List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    private TestContext context;
    private TestInterpretationContext ec;
    private TestConversionRuleAction action;

    @Before
    public void setUp() {
        context = new TestContext();
        // SaxEventInterpreter has a public no‑arg constructor in the real library;
        // for the purpose of this test we can safely pass null because the interpreter
        // is not used by the code under test.
        ec = new TestInterpretationContext(context, null);
        action = new TestConversionRuleAction();
        action.setContext(context);
    }

    /** --------------------------------------------------------------
     *  1. Missing conversionWord attribute – should set inError and
     *     record the appropriate error message.
     *  -------------------------------------------------------------- */
    @Test
    public void begin_missingConversionWord_setsError() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "some.Class");

        action.begin(ec, "conversionRule", attrs);

        assertTrue("Action should be in error state", action.inError);
        assertEquals(1, action.getErrorMessages().size());
        assertEquals("No 'conversionWord' attribute in <conversionRule>", action.getErrorMessages().get(0));
        // No entry should be created in the context
        assertNull(context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    /** --------------------------------------------------------------
     *  2. Missing converterClass attribute – should set inError and
     *     forward the error to the interpretation context.
     *  -------------------------------------------------------------- */
    @Test
    public void begin_missingConverterClass_setsErrorAndAddsToEc() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        action.begin(ec, "conversionRule", attrs);

        assertTrue("Action should be in error state", action.inError);
        assertTrue("Interpretation context should have recorded an error",
                ec.getErrorMessages().contains("No 'converterClass' attribute in <conversionRule>"));
        // Registry must still be absent
        assertNull(context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    /** --------------------------------------------------------------
     *  3. Successful registration when the registry does not yet exist.
     *  -------------------------------------------------------------- */
    @Test
    public void begin_successfulCreatesRegistry() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");

        action.begin(ec, "conversionRule", attrs);

        assertFalse("Action should not be in error state", action.inError);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Registry should have been created", registry);
        assertEquals("my.package.MyConverter", registry.get("myWord"));
    }

    /** --------------------------------------------------------------
     *  4. Successful registration when a registry already exists.
     *  -------------------------------------------------------------- */
    @Test
    public void begin_successfulAddsToExistingRegistry() throws Exception {
        // Pre‑populate the registry with a dummy entry
        Map<String, String> preExisting = new HashMap<>();
        preExisting.put("existing", "existing.Class");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, preExisting);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "newWord");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "new.Class");

        action.begin(ec, "conversionRule", attrs);

        assertFalse("Action should not be in error state", action.inError);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertEquals(2, registry.size());
        assertEquals("existing.Class", registry.get("existing"));
        assertEquals("new.Class", registry.get("newWord"));
    }

    /** --------------------------------------------------------------
     *  5. Exception while accessing the registry (e.g., wrong type) – should
     *     set inError and record a generic error message.
     *  -------------------------------------------------------------- */
    @Test
    public void begin_registryNotMap_causesError() throws Exception {
        // Put a non‑Map object under the expected key to provoke a ClassCastException
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, "I am not a map");

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "some.Class");

        action.begin(ec, "conversionRule", attrs);

        assertTrue("Action should be in error state", action.inError);
        assertEquals(1, action.getErrorMessages().size());
        assertEquals("Could not add conversion rule to PatternLayout.", action.getErrorMessages().get(0));
    }

    /** --------------------------------------------------------------
     *  6. The empty end() and finish() methods must not throw.
     *  -------------------------------------------------------------- */
    @Test
    public void end_and_finish_doNotThrow() throws Exception {
        // Simply invoke the methods – they are no‑ops.
        action.end(ec, "conversionRule");
        action.finish(ec);
        // No assertions needed; the test will fail if an exception is thrown.
    }
}

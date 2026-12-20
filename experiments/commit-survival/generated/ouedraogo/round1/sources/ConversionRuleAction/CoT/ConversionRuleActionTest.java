package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConversionRuleAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal registration of a conversion rule when the registry does not exist</li>
 *   <li>registration when a registry is already present</li>
 *   <li>error handling when required attributes are missing</li>
 *   <li>exception handling when the object stored under the registry key is of an unexpected type</li>
 * </ul>
 */
public class ConversionRuleActionTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation used only for the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name;
        private final StatusManager statusManager = new TestStatusManager();

        @Override public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public void addStatus(Status status) { /* no‑op for tests */ }
        @Override public StatusManager getStatusManager() { return statusManager; }

        // -----------------------------------------------------------------
        // The remaining Context methods are not required for the current
        // test suite. They are implemented as no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void addTurboFilter(Object filter) {}
        @Override public void removeTurboFilter(Object filter) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setFrameworkPackages(String[] frameworkPackages) {}
        @Override public String[] getFrameworkPackages() { return new String[0]; }
        @Override public void setName(String name, boolean set) {}
        @Override public void setObject(String key, Object o) {}
        @Override public void addShutdownHook(Runnable runnable) {}
        @Override public void removeShutdownHook(Runnable runnable) {}
        @Override public void setConfigLocation(String location) {}
        @Override public String getConfigLocation() { return null; }
        @Override public void setContextName(String contextName) {}
        @Override public String getContextName() { return null; }
    }

    /** Minimal {@link StatusManager} implementation – does nothing. */
    private static class TestStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return 0; }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(); }
        @Override public void clear() {}
    }

    /** Dummy {@link SaxEventInterpreter} – no behaviour is needed. */
    private static class DummySaxEventInterpreter implements ch.qos.logback.core.joran.spi.SaxEventInterpreter {
        // No methods to implement for the purpose of these tests.
    }

    /** A subclass that captures calls to {@code addError} so that we can assert on the
     *  generated error messages without needing a real {@link StatusManager}. */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            // intentionally do NOT call super.addError(msg) – we want to avoid
            // interactions with a real StatusManager.
        }

        @Override
        public void addInfo(String msg) {
            // suppress noisy info output during tests
        }
    }

    /* --------------------------------------------------------------------- */
    /* Public methods of ConversionRuleAction (extracted)                   */
    /* --------------------------------------------------------------------- */
    // public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes)
    // public void end(SaxEventInterpretationContext ec, String n)
    // public void finish(SaxEventInterpretationContext ec)

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    /** Helper to create a fresh {@link SaxEventInterpretationContext} for each test. */
    private SaxEventInterpretationContext newInterpretationContext(Context ctx) {
        return new SaxEventInterpretationContext(ctx, new DummySaxEventInterpreter());
    }

    /** Helper to create an {@link AttributesImpl} with the two required attributes. */
    private AttributesImpl attributes(String conversionWord, String converterClass) {
        AttributesImpl atts = new AttributesImpl();
        if (conversionWord != null) {
            atts.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE,
                    "CDATA", conversionWord);
        }
        if (converterClass != null) {
            atts.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE,
                    "CDATA", converterClass);
        }
        return atts;
    }

    @Test
    public void testBeginCreatesRegistryWhenAbsent() {
        // Arrange
        TestContext ctx = new TestContext();
        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        action.setContext(ctx);

        AttributesImpl atts = attributes("foo", "java.lang.String");

        // Act
        action.begin(ec, "conversionRule", atts);

        // Assert
        assertFalse("inError should be false for a successful registration", action.inError);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Registry should have been created", registry);
        assertEquals("java.lang.String", registry.get("foo"));
    }

    @Test
    public void testBeginAddsToExistingRegistry() {
        // Arrange
        TestContext ctx = new TestContext();
        // pre‑populate the registry with a dummy entry
        Map<String, String> existing = new HashMap<>();
        existing.put("existing", "com.example.ExistingConverter");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, existing);

        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        action.setContext(ctx);

        AttributesImpl atts = attributes("newWord", "com.example.NewConverter");

        // Act
        action.begin(ec, "conversionRule", atts);

        // Assert
        assertFalse("inError should be false when adding to an existing registry", action.inError);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull(registry);
        assertEquals("com.example.ExistingConverter", registry.get("existing"));
        assertEquals("com.example.NewConverter", registry.get("newWord"));
    }

    @Test
    public void testBeginMissingConversionWordSetsError() {
        // Arrange
        TestContext ctx = new TestContext();
        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        action.setContext(ctx);

        // conversionWord is omitted
        AttributesImpl atts = attributes(null, "java.lang.String");

        // Act
        action.begin(ec, "conversionRule", atts);

        // Assert
        assertTrue("inError must be true when conversionWord is missing", action.inError);
        assertEquals("No 'conversionWord' attribute in <conversionRule>", action.lastErrorMessage);
        // Registry must not be created
        assertNull(ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    @Test
    public void testBeginMissingConverterClassSetsError() {
        // Arrange
        TestContext ctx = new TestContext();
        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        action.setContext(ctx);

        // converterClass is omitted
        AttributesImpl atts = attributes("foo", null);

        // Act
        action.begin(ec, "conversionRule", atts);

        // Assert
        assertTrue("inError must be true when converterClass is missing", action.inError);
        // The error message is added via ec.addError (not via addError), so we only verify the flag.
        assertNull(ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    @Test
    public void testBeginHandlesUnexpectedRegistryObjectType() {
        // Arrange
        TestContext ctx = new TestContext();
        // Store a String under the registry key to provoke a ClassCastException
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, "I am not a map");

        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        action.setContext(ctx);

        AttributesImpl atts = attributes("abc", "java.lang.String");

        // Act
        action.begin(ec, "conversionRule", atts);

        // Assert
        assertTrue("inError must be true when an exception occurs while updating the registry", action.inError);
        assertEquals("Could not add conversion rule to PatternLayout.", action.lastErrorMessage);
        // The original (wrong) object should remain unchanged
        assertEquals("I am not a map", ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    @Test
    public void testEndDoesNothing() {
        // The end method is intentionally empty; we simply verify that it can be called
        // without throwing an exception.
        TestContext ctx = new TestContext();
        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(ctx);

        // Act & Assert – no exception should be thrown
        action.end(ec, "conversionRule");
    }

    @Test
    public void testFinishDoesNothing() {
        // Similar to testEnd, just ensure the method can be invoked.
        TestContext ctx = new TestContext();
        SaxEventInterpretationContext ec = newInterpretationContext(ctx);
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(ctx);

        // Act & Assert – no exception should be thrown
        action.finish(ec);
    }
}

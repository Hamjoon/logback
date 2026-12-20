package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /**
     * Simple proxy that mimics a {@link Context}. It only implements the
     * {@code getObject} and {@code putObject} methods that are required by
     * {@link ConversionRuleAction#begin(...)}. All other methods simply return
     * {@code null} or do nothing.
     */
    private static Context createTestContext(final Map<String, Object> backingMap) {
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        String name = method.getName();
                        if ("getObject".equals(name) && args != null && args.length == 1) {
                            return backingMap.get(args[0]);
                        }
                        if ("putObject".equals(name) && args != null && args.length == 2) {
                            backingMap.put((String) args[0], args[1]);
                            return null;
                        }
                        // the rest of the Context API is not needed for the tests
                        return null;
                    }
                });
    }

    /**
     * Subclass of {@link ConversionRuleAction} that records the last error
     * message passed to {@code addError(String)} and exposes the protected
     * {@code inError} flag.
     */
    private static class TestConversionRuleAction extends ConversionRuleAction {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public boolean isInError() {
            return inError;
        }
    }

    /**
     * Subclass of {@link SaxEventInterpretationContext} that records the last
     * error message added via {@code addError(String)}.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {
        private String lastErrorMessage = null;

        public TestInterpretationContext(Context context,
                                         ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /** --------------------------------------------------------------------
     *  1. Normal flow – both attributes are present and non‑empty.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginRegistersConversionRuleSuccessfully() {
        // prepare a backing map that will act as the Context's object store
        Map<String, Object> contextStore = new HashMap<>();
        Context testContext = createTestContext(contextStore);

        // interpretation context (no interpreter needed for this test)
        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext); // required by ContextAwareBase

        // the action under test
        TestConversionRuleAction action = new TestConversionRuleAction();
        action.setContext(testContext);

        // build attributes with valid values
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");

        // invoke the method under test
        action.begin(ic, "conversionRule", attrs);

        // assertions
        assertFalse("Action should not be in error state", action.isInError());
        @SuppressWarnings("unchecked")
        Map<String, String> ruleRegistry = (Map<String, String>) contextStore.get(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Rule registry must have been created", ruleRegistry);
        assertEquals("Converter class must be registered under the conversion word",
                "my.package.MyConverter", ruleRegistry.get("myWord"));
    }

    /** --------------------------------------------------------------------
     *  2. Missing conversionWord attribute – should set inError and record error.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginMissingConversionWord() {
        Context testContext = createTestContext(new HashMap<>());
        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext);

        TestConversionRuleAction action = new TestConversionRuleAction();
        action.setContext(testContext);

        AttributesImpl attrs = new AttributesImpl();
        // only converterClass present
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");

        action.begin(ic, "conversionRule", attrs);

        assertTrue("Action must be in error state when conversionWord is missing", action.isInError());
        assertEquals("No 'conversionWord' attribute in <conversionRule>", action.getLastErrorMessage());
    }

    /** --------------------------------------------------------------------
     *  3. Missing converterClass attribute – should set inError and report via IC.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginMissingConverterClass() {
        Context testContext = createTestContext(new HashMap<>());
        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext);

        TestConversionRuleAction action = new TestConversionRuleAction();
        action.setContext(testContext);

        AttributesImpl attrs = new AttributesImpl();
        // only conversionWord present
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        action.begin(ic, "conversionRule", attrs);

        assertTrue("Action must be in error state when converterClass is missing", action.isInError());
        assertEquals("No 'converterClass' attribute in <conversionRule>", ic.getLastErrorMessage());
    }

    /** --------------------------------------------------------------------
     *  4. Empty string values – OptionHelper treats empty as null/empty.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginEmptyAttributes() {
        Context testContext = createTestContext(new HashMap<>());
        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext);

        TestConversionRuleAction action = new TestConversionRuleAction();
        action.setContext(testContext);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "   "); // whitespace only
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "");

        action.begin(ic, "conversionRule", attrs);

        // conversionWord is considered empty → error reported by action
        assertTrue(action.isInError());
        assertEquals("No 'conversionWord' attribute in <conversionRule>", action.getLastErrorMessage());
    }

    /** --------------------------------------------------------------------
     *  5. Exception while accessing the rule registry (e.g., wrong type) – should
     *     be caught and reported.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginExceptionDuringRegistryUpdate() {
        // Prepare a context that returns a non‑Map object for the registry key,
        // causing a ClassCastException inside the begin() method.
        Map<String, Object> store = new HashMap<>();
        store.put(CoreConstants.PATTERN_RULE_REGISTRY, "I am not a map");
        Context testContext = createTestContext(store);

        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext);

        TestConversionRuleAction action = new TestConversionRuleAction();
        action.setContext(testContext);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");

        action.begin(ic, "conversionRule", attrs);

        assertTrue("Action must be in error state when an exception occurs", action.isInError());
        assertEquals("Could not add conversion rule to PatternLayout.", action.getLastErrorMessage());
    }

    /** --------------------------------------------------------------------
     *  6. Verify that the no‑op end() and finish() methods do not throw.
     *  ------------------------------------------------------------------- */
    @Test
    public void testEndAndFinishDoNotThrow() {
        Context testContext = createTestContext(new HashMap<>());
        TestInterpretationContext ic = new TestInterpretationContext(testContext, null);
        ic.setContext(testContext);

        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(testContext);

        // both methods are empty; the test simply ensures they complete without exception
        action.end(ic, "conversionRule");
        action.finish(ic);
    }
}

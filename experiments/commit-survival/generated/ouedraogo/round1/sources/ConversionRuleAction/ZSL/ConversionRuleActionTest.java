package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /**
     * Helper to create a mock {@link Attributes} instance that returns the supplied
     * values for the two attributes used by {@link ConversionRuleAction}.
     */
    private Attributes createAttributes(final String conversionWord, final String converterClass) {
        return new Attributes() {
            @Override public int getLength() { return 2; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return "CDATA"; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) {
                if (JoranConstants.CONVERSION_WORD_ATTRIBUTE.equals(localName) && conversionWord != null) {
                    return conversionWord;
                }
                if (JoranConstants.CONVERTER_CLASS_ATTRIBUTE.equals(localName) && converterClass != null) {
                    return converterClass;
                }
                return null;
            }
            @Override public String getValue(String qName) {
                if (JoranConstants.CONVERSION_WORD_ATTRIBUTE.equals(qName)) {
                    return conversionWord;
                }
                if (JoranConstants.CONVERTER_CLASS_ATTRIBUTE.equals(qName)) {
                    return converterClass;
                }
                return null;
            }
        };
    }

    /**
     * Creates a fresh {@link ConversionRuleAction} with a real {@link Context}
     * and {@link SaxEventInterpretationContext}. The {@link SaxEventInterpreter}
     * argument is not used by the code under test, therefore a dummy instance
     * (null) is sufficient.
     */
    private static class Fixture {
        final Context context;
        final SaxEventInterpretationContext ec;
        final ConversionRuleAction action;

        Fixture() {
            this.context = new ContextBase();
            this.ec = new SaxEventInterpretationContext(context, null);
            this.action = new ConversionRuleAction();
            this.action.setContext(context);
        }
    }

    @Test
    public void testSuccessfulRegistrationCreatesNewRegistry() throws Exception {
        Fixture f = new Fixture();

        // Ensure the registry is not present before the call
        assertNull(f.context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));

        Attributes attrs = createAttributes("myWord", "my.package.MyConverter");
        f.action.begin(f.ec, "conversionRule", attrs);

        // Verify that the registry has been created and contains the mapping
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) f.context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Registry should have been created", registry);
        assertEquals("my.package.MyConverter", registry.get("myWord"));
        assertFalse("Action should not be in error state", f.action.inError);
    }

    @Test
    public void testSuccessfulRegistrationAddsToExistingRegistry() throws Exception {
        Fixture f = new Fixture();

        // Pre‑populate a registry with an existing entry
        Map<String, String> preExisting = new HashMap<>();
        preExisting.put("oldWord", "old.package.OldConverter");
        f.context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, preExisting);

        Attributes attrs = createAttributes("newWord", "new.package.NewConverter");
        f.action.begin(f.ec, "conversionRule", attrs);

        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) f.context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull(registry);
        assertEquals(2, registry.size());
        assertEquals("old.package.OldConverter", registry.get("oldWord"));
        assertEquals("new.package.NewConverter", registry.get("newWord"));
        assertFalse(f.action.inError);
    }

    @Test
    public void testMissingConversionWordSetsErrorFlag() throws Exception {
        Fixture f = new Fixture();

        // conversionWord is null, converterClass is supplied
        Attributes attrs = createAttributes(null, "some.package.Converter");
        f.action.begin(f.ec, "conversionRule", attrs);

        assertTrue("Action should be in error state when conversionWord is missing", f.action.inError);
        // Registry must remain untouched
        assertNull(f.context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    @Test
    public void testMissingConverterClassSetsErrorFlag() throws Exception {
        Fixture f = new Fixture();

        // conversionWord is supplied, converterClass is null
        Attributes attrs = createAttributes("wordOnly", null);
        f.action.begin(f.ec, "conversionRule", attrs);

        assertTrue("Action should be in error state when converterClass is missing", f.action.inError);
        // Registry must remain untouched
        assertNull(f.context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
    }

    @Test
    public void testExceptionDuringRegistrationSetsErrorFlag() throws Exception {
        // Create a context whose registry map throws on put()
        Context faultyContext = new ContextBase() {
            @Override
            public Object getObject(String key) {
                if (CoreConstants.PATTERN_RULE_REGISTRY.equals(key)) {
                    return new HashMap<String, String>() {
                        @Override
                        public String put(String k, String v) {
                            throw new RuntimeException("simulated failure");
                        }
                    };
                }
                return super.getObject(key);
            }
        };

        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(faultyContext, null);
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(faultyContext);

        Attributes attrs = createAttributes("badWord", "bad.package.BadConverter");
        action.begin(ec, "conversionRule", attrs);

        assertTrue("Action should be in error state after exception", action.inError);
        // The registry should still be the faulty map (still present) but without the new entry
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) faultyContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull(registry);
        assertFalse("Entry should not have been added due to exception", registry.containsKey("badWord"));
    }
}

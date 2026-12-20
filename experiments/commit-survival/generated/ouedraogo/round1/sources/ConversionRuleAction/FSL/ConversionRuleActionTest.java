package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /**
     * Minimal {@link Context} implementation that stores objects in a map.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> map = new HashMap<>();

        @Override
        public Object getObject(String key) {
            return map.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            map.put(key, value);
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented as no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void reset() {}
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void addTurboFilter(Object filter) {}
        @Override public void resetTurboFilters() {}
    }

    /**
     * Dummy {@link SaxEventInterpreter}.  The {@link ConversionRuleAction}
     * does not interact with it, therefore an empty implementation is sufficient.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No methods are required for the current tests.
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} with a fresh
     * {@link SimpleContext}.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new SimpleContext(), new DummySaxEventInterpreter());
    }

    @Test
    public void testBeginMissingConversionWord() {
        // arrange
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ec = newInterpretationContext();
        action.setContext(ec.getContext());

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", null);
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "some.Class");

        // overwrite conversionWord with null (simulating missing attribute)
        attrs.setValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE, null);

        // act
        action.begin(ec, "conversionRule", attrs);

        // assert
        assertTrue("inError should be true when conversionWord is missing", action.inError);
    }

    @Test
    public void testBeginMissingConverterClass() {
        // arrange
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ec = newInterpretationContext();
        action.setContext(ec.getContext());

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", null); // missing

        // act
        action.begin(ec, "conversionRule", attrs);

        // assert
        assertTrue("inError should be true when converterClass is missing", action.inError);
    }

    @Test
    public void testBeginSuccessfulRegistrationCreatesRegistry() {
        // arrange
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ec = newInterpretationContext();
        action.setContext(ec.getContext());

        String word = "myWord";
        String clazz = "my.package.MyConverter";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", word);
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", clazz);

        // act
        action.begin(ec, "conversionRule", attrs);

        // assert
        assertFalse("inError should be false on successful registration", action.inError);
        Object registryObj = ec.getContext().getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Pattern rule registry should have been created", registryObj);
        assertTrue("Registry should be a Map", registryObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) registryObj;
        assertEquals("Converter class should be stored under the conversion word", clazz, registry.get(word));
    }

    @Test
    public void testBeginSuccessfulRegistrationAppendsToExistingRegistry() {
        // arrange
        SimpleContext ctx = new SimpleContext();
        // pre‑populate the registry with a dummy entry
        Map<String, String> preMap = new HashMap<>();
        preMap.put("existing", "existing.Class");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, preMap);

        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(ctx, new DummySaxEventInterpreter());

        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(ctx);

        String newWord = "newWord";
        String newClass = "new.package.NewConverter";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", newWord);
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", newClass);

        // act
        action.begin(ec, "conversionRule", attrs);

        // assert
        assertFalse("inError should be false when registration succeeds", action.inError);
        Object registryObj = ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull(registryObj);
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) registryObj;
        assertEquals("Existing entry must remain unchanged", "existing.Class", registry.get("existing"));
        assertEquals("New entry must be added", newClass, registry.get(newWord));
        assertEquals("Registry size must be 2", 2, registry.size());
    }

    @Test
    public void testBeginHandlesExceptionDuringRegistryAccess() {
        // arrange a Context that throws when getObject is called
        Context faultyContext = new Context() {
            @Override public Object getObject(String key) {
                throw new RuntimeException("simulated failure");
            }
            @Override public void putObject(String key, Object value) {
                // no‑op
            }
            // stub out the rest of the Context contract
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setStatusManager(StatusManager sm) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void reset() {}
            @Override public void register(Object obj) {}
            @Override public void deregister(Object obj) {}
            @Override public void addListener(Object listener) {}
            @Override public void removeListener(Object listener) {}
            @Override public void addTurboFilter(Object filter) {}
            @Override public void resetTurboFilters() {}
        };

        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(faultyContext, new DummySaxEventInterpreter());

        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(faultyContext);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "some.Class");

        // act
        action.begin(ec, "conversionRule", attrs);

        // assert
        assertTrue("inError must be true when an exception occurs", action.inError);
    }
}

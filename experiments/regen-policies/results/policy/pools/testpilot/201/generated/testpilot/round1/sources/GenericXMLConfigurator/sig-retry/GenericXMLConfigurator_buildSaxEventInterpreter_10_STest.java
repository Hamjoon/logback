package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_STest {

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} used only for testing.
     * The abstract {@code addInstanceRules} method is overridden with a no‑op
     * implementation because rule registration is irrelevant for this test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No rules needed for the purpose of this test.
        }
    }

    /**
     * Verifies that {@code GenericXMLConfigurator#buildSaxEventInterpreter(List<SaxEvent>)}
     * correctly creates and wires a {@link SaxEventInterpreter} instance.
     *
     * <p>The test performs the following checks:
     * <ul>
     *   <li>The private {@code saxEventInterpreter} field is populated with a non‑null instance.</li>
     *   <li>The interpreter is of type {@link SaxEventInterpreter}.</li>
     *   <li>The interpreter holds the exact list of {@link SaxEvent}s supplied to the method.</li>
     *   <li>The {@link SaxEventInterpretationContext} inside the interpreter contains a {@link SimpleRuleStore}
     *       and a {@link DefaultNestedComponentRegistry}.</li>
     * </ul>
     *
     * <p>Because {@code buildSaxEventInterpreter} is {@code protected}, the test invokes it via reflection.
     */
    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal list of SaxEvents using SaxEventRecorder.
        // -----------------------------------------------------------------
        Context recorderContext = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(recorderContext);
        String xml = "<configuration></configuration>";
        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        // The public API of SaxEventRecorder in the version used by the kata
        // provides the method {@code getSaxEventList()} (not {@code getSaxEvents()}).
        @SuppressWarnings("unchecked")
        List<SaxEvent> saxEvents = (List<SaxEvent>) recorder.getClass()
                .getMethod("getSaxEventList")
                .invoke(recorder);

        // -----------------------------------------------------------------
        // 2. Create a concrete GenericXMLConfigurator instance and inject a Context.
        // -----------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();
        Context context = new ContextBase();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // -----------------------------------------------------------------
        java.lang.reflect.Method buildMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("buildSaxEventInterpreter", List.class);
        buildMethod.setAccessible(true);
        buildMethod.invoke(configurator, saxEvents);

        // -----------------------------------------------------------------
        // 4. Retrieve the private saxEventInterpreter field.
        // -----------------------------------------------------------------
        Field interpreterField = GenericXMLConfigurator.class
                .getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        Object interpreterObj = interpreterField.get(configurator);
        assertNotNull("saxEventInterpreter should have been created", interpreterObj);
        assertTrue("Interpreter must be a SaxEventInterpreter",
                interpreterObj instanceof SaxEventInterpreter);
        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterObj;

        // -----------------------------------------------------------------
        // 5. Verify that the interpreter holds the exact list we passed.
        // -----------------------------------------------------------------
        Field listField = SaxEventInterpreter.class
                .getDeclaredField("saxEventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> storedList = (List<SaxEvent>) listField.get(interpreter);
        assertSame("Interpreter must keep the original SaxEvent list",
                saxEvents, storedList);

        // -----------------------------------------------------------------
        // 6. Verify the interpretation context wiring.
        // -----------------------------------------------------------------
        Field icField = SaxEventInterpreter.class
                .getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object icObj = icField.get(interpreter);
        assertNotNull("InterpretationContext must be set", icObj);
        assertTrue("InterpretationContext must be a SaxEventInterpretationContext",
                icObj instanceof SaxEventInterpretationContext);
        SaxEventInterpretationContext ic = (SaxEventInterpretationContext) icObj;

        // 6a. RuleStore must be a SimpleRuleStore
        Field ruleStoreField = SaxEventInterpretationContext.class
                .getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        Object ruleStore = ruleStoreField.get(ic);
        assertTrue("RuleStore should be a SimpleRuleStore",
                ruleStore instanceof SimpleRuleStore);

        // 6b. ComponentRegistry must be a DefaultNestedComponentRegistry
        Field componentRegistryField = SaxEventInterpretationContext.class
                .getDeclaredField("componentRegistry");
        componentRegistryField.setAccessible(true);
        Object componentRegistry = componentRegistryField.get(ic);
        assertTrue("ComponentRegistry should be a DefaultNestedComponentRegistry",
                componentRegistry instanceof DefaultNestedComponentRegistry);
    }
}

package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_STest {

    /**
     * Subclass that exposes the protected {@code buildSaxEventInterpreter} method,
     * the {@code saxEventInterpreter} field and provides a concrete implementation
     * of the abstract {@code setImplicitRuleSupplier} method.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {

        /** expose the protected build method */
        public void invokeBuild(List<SaxEvent> events) {
            super.buildSaxEventInterpreter(events);
        }

        /** expose the interpreter for assertions */
        public SaxEventInterpreter getInterpreter() {
            return this.saxEventInterpreter;
        }

        /** the abstract method required by {@link GenericXMLConfigurator} */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test
        }
    }

    /** Helper to set a (possibly protected) field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field field = cls.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in hierarchy of " + target);
    }

    /** Helper to read a (possibly protected) field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field field = cls.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in hierarchy of " + target);
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Minimal but valid context and rule store
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore(context);

        // Mock collaborators required by GenericXMLConfigurator
        ConfigurationWatchListUtil watchListUtil = Mockito.mock(ConfigurationWatchListUtil.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor modelProcessor = new DefaultProcessor(context, mic);

        // Create the testable configurator and inject the required fields
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        setField(configurator, "context", context);
        setField(configurator, "ruleStore", ruleStore);
        setField(configurator, "configurationWatchListUtil", watchListUtil);
        setField(configurator, "modelProcessor", modelProcessor);
        // model and modelInterpretationContext are optional for this test – leave them null
        setField(configurator, "model", null);
        setField(configurator, "modelInterpretationContext", null);

        // Prepare a tiny list of SaxEvents (just a START_DOCUMENT event)
        List<SaxEvent> events = new ArrayList<>();
        events.add(new SaxEvent(SaxEvent.Type.START_DOCUMENT, null, null));

        // ----- act -----------------------------------------------------------
        configurator.invokeBuild(events);

        // ----- assert --------------------------------------------------------
        SaxEventInterpreter interpreter = configurator.getInterpreter();
        assertNotNull("SaxEventInterpreter should have been created", interpreter);

        // Verify that the interpreter holds the same rule store instance
        Object interpreterRuleStore = getField(interpreter, "ruleStore");
        assertSame("Interpreter must use the configurator's RuleStore", ruleStore, interpreterRuleStore);

        // Verify that the interpreter received the exact list we passed
        @SuppressWarnings("unchecked")
        List<SaxEvent> storedEvents = (List<SaxEvent>) getField(interpreter, "saxEvents");
        assertSame("Interpreter must retain the original SaxEvent list", events, storedEvents);

        // Verify that the interpretation context inside the interpreter has the correct Context
        Object interpretationContext = getField(interpreter, "interpretationContext");
        Object icContext = getField(interpretationContext, "context");
        assertSame("InterpretationContext must contain the configurator's Context", context, icContext);
    }
}

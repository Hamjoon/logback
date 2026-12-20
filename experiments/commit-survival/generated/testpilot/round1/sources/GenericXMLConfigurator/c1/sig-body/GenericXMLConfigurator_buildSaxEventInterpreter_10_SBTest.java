package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_SBTest {

    /**
     * Subclass that makes the protected {@code buildSaxEventInterpreter} method
     * and the {@code saxEventInterpreter} field visible for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        TestableGenericXMLConfigurator(Context context) {
            setContext(context);
        }

        /** expose the protected method */
        void callBuildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            super.buildSaxEventInterpreter(saxEvents);
        }

        /** expose the interpreter created by the protected method */
        SaxEventInterpreter getSaxEventInterpreter() {
            return this.saxEventInterpreter;
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() {
        // Arrange – create a minimal Logback context and a configurator instance
        Context context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator(context);

        // Prepare a tiny XML fragment and record its SAX events
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>" +
                     "</configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.record(xml);
        List<SaxEvent> saxEvents = recorder.getSaxEvents();

        // Act – invoke the method under test
        configurator.callBuildSaxEventInterpreter(saxEvents);

        // Assert – the interpreter should be created and correctly wired
        SaxEventInterpreter interpreter = configurator.getSaxEventInterpreter();
        assertNotNull("SaxEventInterpreter should have been created", interpreter);

        // The interpreter must hold a SimpleRuleStore (the default used by the method)
        assertTrue("RuleStore should be a SimpleRuleStore",
                interpreter.getRuleStore() instanceof SimpleRuleStore);

        // The interpretation context must reference the same Logback context we supplied
        assertSame("InterpretationContext should contain the supplied Context",
                context, interpreter.getSaxEventInterpretationContext().getContext());

        // The initial element path should be empty (root of the configuration)
        assertTrue("Initial element path should be empty",
                interpreter.getSaxEventInterpretationContext().getElementPath().isEmpty());
    }
}

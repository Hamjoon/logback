package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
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

        /**
         * {@link GenericXMLConfigurator} became abstract in newer Logback versions.
         * The only abstract method is {@code setImplicitRuleSupplier}, which is not
         * needed for this test, so we provide a no‑op implementation.
         */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this unit test.
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // Arrange – create a minimal Logback context and a configurator instance
        Context context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator(context);

        // Prepare a tiny XML fragment and record its SAX events
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>" +
                     "</configuration>";

        // SaxEventRecorder now requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The recorder no longer has a simple String‑based record method;
        // we feed it via an InputSource built from a StringReader.
        recorder.record(new InputSource(new StringReader(xml)));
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

        // (Optional) Verify that the interpreter has been initialized with an empty element path.
        // The element path is managed internally; we only check that the path size is zero.
        assertEquals("Initial element path should be empty",
                0,
                interpreter.getSaxEventInterpretationContext()
                         .getElementPath()
                         .size());
    }
}

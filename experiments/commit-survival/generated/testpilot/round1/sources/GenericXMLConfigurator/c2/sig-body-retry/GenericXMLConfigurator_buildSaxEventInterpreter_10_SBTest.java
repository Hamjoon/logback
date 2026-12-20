package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_SBTest {

    /**
     * Subclass that makes the protected {@code buildSaxEventInterpreter} method
     * and the {@code saxEventInterpreter} field visible for testing.
     * It also provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }

        public void exposeBuildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // call the protected method defined in GenericXMLConfigurator
            super.buildSaxEventInterpreter(saxEvents);
        }

        public SaxEventInterpreter getSaxEventInterpreter() {
            return this.saxEventInterpreter;
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a minimal Context (mock is sufficient)
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // ------------------------------------------------------------
        // 2. Record a tiny XML document into a list of SaxEvent objects
        // ------------------------------------------------------------
        String xml = "<configuration></configuration>";
        ByteArrayInputStream xmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // SaxEventRecorder now requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        recorder.record(xmlStream);
        List<SaxEvent> saxEvents = recorder.getSaxEvents();

        // ------------------------------------------------------------
        // 3. Instantiate the configurator and invoke the method under test
        // ------------------------------------------------------------
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(mockContext);
        configurator.exposeBuildSaxEventInterpreter(saxEvents);

        // ------------------------------------------------------------
        // 4. Retrieve the interpreter that the configurator built
        // ------------------------------------------------------------
        SaxEventInterpreter interpreter = configurator.getSaxEventInterpreter();
        assertNotNull("SaxEventInterpreter should have been created", interpreter);

        // ------------------------------------------------------------
        // 5. Verify that the interpreter holds the same list of events
        // ------------------------------------------------------------
        assertThat("Interpreter should retain the supplied SaxEvent list",
                interpreter.getSaxEventList(), is(sameInstance(saxEvents)));

        // ------------------------------------------------------------
        // 6. Verify that a SimpleRuleStore was used
        // ------------------------------------------------------------
        assertThat("RuleStore should be an instance of SimpleRuleStore",
                interpreter.getRuleStore(), instanceOf(SimpleRuleStore.class));

        // ------------------------------------------------------------
        // 7. Verify that the interpretation context received the Context
        // ------------------------------------------------------------
        assertNotNull("InterpretationContext must not be null",
                interpreter.getInterpretationContext());
        assertSame("InterpretationContext must contain the same Context that was set on the configurator",
                mockContext,
                interpreter.getInterpretationContext().getContext());

        // ------------------------------------------------------------
        // 8. Verify that the initial element path is the empty path (root)
        // ------------------------------------------------------------
        assertThat("Initial element path should be empty (root)",
                interpreter.getInterpretationContext().getElementPath(),
                is(new ElementPath()));
    }
}

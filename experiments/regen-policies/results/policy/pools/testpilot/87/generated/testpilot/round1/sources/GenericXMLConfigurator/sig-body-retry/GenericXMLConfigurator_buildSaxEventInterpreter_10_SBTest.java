package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_SBTest {

    /**
     * Subclass that exposes the protected {@code buildSaxEventInterpreter} method
     * and provides a concrete implementation for the abstract {@code setImplicitRuleSupplier}
     * method.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the purpose of the test – the default implementation is not needed.
        }

        void callBuildSaxEventInterpreter(List<SaxEvent> events) {
            // invoke the protected method from the superclass
            super.buildSaxEventInterpreter(events);
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock a Context – the configurator only stores the reference.
        Context mockContext = Mockito.mock(Context.class);

        // Create the testable configurator and inject the mock context.
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(mockContext);

        // Record a minimal XML document into a list of SaxEvent objects.
        String xml = "<configuration></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        recorder.record(new InputSource(new ByteArrayInputStream(xml.getBytes())));
        List<SaxEvent> saxEvents = recorder.getSaxEventList();

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        configurator.callBuildSaxEventInterpreter(saxEvents);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Access the protected field 'saxEventInterpreter' via reflection.
        Field interpreterField = GenericXMLConfigurator.class
                .getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        Object interpreterObj = interpreterField.get(configurator);
        assertNotNull("saxEventInterpreter should have been created", interpreterObj);
        assertTrue("saxEventInterpreter should be of type SaxEventInterpreter",
                interpreterObj instanceof SaxEventInterpreter);
        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterObj;

        // Verify that the interpreter holds the same RuleStore that the configurator uses.
        Method getRuleStoreMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("getRuleStore");
        getRuleStoreMethod.setAccessible(true);
        RuleStore configuratorRuleStore = (RuleStore) getRuleStoreMethod.invoke(configurator);
        assertSame("RuleStore used by interpreter must be the configurator's RuleStore",
                configuratorRuleStore, interpreter.getRuleStore());

        // Verify that the interpreter's interpretation context has the injected Context.
        SaxEventInterpretationContext ic = interpreter.getSaxEventInterpretationContext();
        assertNotNull("InterpretationContext should not be null", ic);
        assertSame("Context should be propagated to the interpretation context",
                mockContext, ic.getContext());

        // Retrieve the internal SaxEvent list from the interpreter via reflection.
        Field listField = SaxEventInterpreter.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> interpreterList = (List<SaxEvent>) listField.get(interpreter);

        // Verify that the interpreter received the exact list of SaxEvents we supplied.
        assertEquals("Interpreter must contain the same number of SaxEvents",
                saxEvents.size(), interpreterList.size());
        assertSame("The SaxEvent list reference should be the same as supplied",
                saxEvents, interpreterList);
    }
}

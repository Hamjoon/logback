package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_STest {

    /**
     * Sub‑class that makes the protected {@code buildSaxEventInterpreter}
     * method visible for the test and provides a concrete implementation of
     * the abstract {@code setImplicitRuleSupplier} method.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {

        /**
         * The {@code GenericXMLConfigurator} declares this method as abstract.
         * For the purpose of this test we do not need any implicit rule
         * supplier, so a no‑op implementation is sufficient.
         */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier required for this test.
        }

        /**
         * Exposes the protected {@code buildSaxEventInterpreter} method so
         * that the test can invoke it.
         */
        void exposeBuild(List<SaxEvent> events) throws JoranException {
            super.buildSaxEventInterpreter(events);
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a configurator with a minimal context
        // ------------------------------------------------------------
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(new ContextBase());

        // an empty list of SaxEvents is sufficient – the method must still
        // initialise its internal interpreter
        List<SaxEvent> emptyEvents = Collections.emptyList();

        // ------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper
        // ------------------------------------------------------------
        configurator.exposeBuild(emptyEvents);

        // ------------------------------------------------------------
        // Assert – the internal SaxEventInterpreter must be created
        // ------------------------------------------------------------
        Field interpreterField = GenericXMLConfigurator.class
                .getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        Object interpreterObj = interpreterField.get(configurator);
        assertNotNull("saxEventInterpreter should be initialised", interpreterObj);
        assertTrue("saxEventInterpreter must be a SaxEventInterpreter",
                interpreterObj instanceof SaxEventInterpreter);

        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterObj;

        // ------------------------------------------------------------
        // Assert – its interpretation context must contain a rule store
        // ------------------------------------------------------------
        Field icField = SaxEventInterpreter.class
                .getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object icObj = icField.get(interpreter);
        assertNotNull("interpretationContext should be initialised", icObj);

        Field ruleStoreField = SaxEventInterpretationContext.class
                .getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        Object ruleStore = ruleStoreField.get(icObj);
        assertNotNull("ruleStore should be initialised", ruleStore);
        assertTrue("ruleStore must be an instance of SimpleRuleStore",
                ruleStore instanceof SimpleRuleStore);
    }
}

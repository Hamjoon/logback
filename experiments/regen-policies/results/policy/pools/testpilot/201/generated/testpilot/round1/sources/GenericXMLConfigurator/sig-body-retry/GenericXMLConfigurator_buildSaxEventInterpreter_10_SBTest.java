package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_SBTest {

    /**
     * Subclass that makes the protected {@code buildSaxEventInterpreter} method
     * publicly accessible for testing and provides a concrete implementation of
     * the abstract {@code setImplicitRuleSupplier} method introduced in newer
     * Logback versions.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {

        /** expose the protected method for the test */
        void exposeBuildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            super.buildSaxEventInterpreter(saxEvents);
        }

        /** expose the rule store for verification */
        RuleStore exposeGetRuleStore() {
            return super.getRuleStore();
        }

        /** required abstract method – no implicit rule supplier is needed for this test */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op: the test does not rely on implicit rule handling.
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a (possibly empty) list of SaxEvents.
        //    The interpreter does not need actual events for the
        //    assertions performed in this test.
        // ------------------------------------------------------------
        List<SaxEvent> saxEvents = new ArrayList<>();

        // ------------------------------------------------------------
        // 2. Create the configurator and inject a Context.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        configurator.exposeBuildSaxEventInterpreter(saxEvents);

        // ------------------------------------------------------------
        // 4. Retrieve the private field 'saxEventInterpreter' via reflection.
        // ------------------------------------------------------------
        Field interpreterField = GenericXMLConfigurator.class
                .getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        Object interpreterObj = interpreterField.get(configurator);
        assertNotNull("saxEventInterpreter should have been created", interpreterObj);
        assertTrue("saxEventInterpreter must be an instance of SaxEventInterpreter",
                interpreterObj instanceof SaxEventInterpreter);

        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterObj;

        // ------------------------------------------------------------
        // 5. Verify that the interpreter's context is the one we supplied.
        // ------------------------------------------------------------
        assertSame("Interpreter's Context should be the one set on the configurator",
                context, interpreter.getSaxEventInterpretationContext().getContext());

        // ------------------------------------------------------------
        // 6. Verify that the interpreter uses the same RuleStore as the configurator.
        // ------------------------------------------------------------
        RuleStore configuratorRuleStore = configurator.exposeGetRuleStore();
        assertSame("Interpreter must use the configurator's RuleStore",
                configuratorRuleStore, interpreter.getRuleStore());
    }
}

package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}.
     * The abstract methods are implemented with empty bodies because the
     * test does not need any specific rule handling.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(ch.qos.logback.core.joran.spi.RuleStore ruleStore) {
            // No instance rules required for this test
        }

        @Override
        protected void addImplicitRules(ch.qos.logback.core.joran.spi.RuleStore ruleStore) {
            // No implicit rules required for this test
        }
    }

    /**
     * Helper that invokes the (protected) {@code getModelInterpretationContext()}
     * method via reflection. The method returns an object whose concrete type
     * is not part of the public API, therefore we treat it as {@code Object}.
     */
    private static Object invokeGetModelInterpretationContext(GenericXMLConfigurator cfg) throws Exception {
        Method m = GenericXMLConfigurator.class.getDeclaredMethod("getModelInterpretationContext");
        m.setAccessible(true);
        return m.invoke(cfg);
    }

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a configurator with a minimal, valid environment
        // -----------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // a real Context implementation
        configurator.setContext(new ContextBase());

        // SimpleRuleStore requires a Context argument
        configurator.setRuleStore(new SimpleRuleStore(configurator.getContext()));

        // The configurator lazily creates its internal model and interpretation
        // context. The first call must create a new ModelInterpretationContext.
        Object micFirst = invokeGetModelInterpretationContext(configurator);
        assertNotNull("ModelInterpretationContext must not be null", micFirst);

        // -----------------------------------------------------------------
        // Verify the internal Model object
        // -----------------------------------------------------------------
        Method getModelMethod = micFirst.getClass().getMethod("getModel");
        Object model = getModelMethod.invoke(micFirst);
        assertNotNull("Model inside ModelInterpretationContext must not be null", model);

        // -----------------------------------------------------------------
        // Verify the internal SaxEventInterpretationContext
        // -----------------------------------------------------------------
        Method getInterpretationContextMethod = micFirst.getClass().getMethod("getInterpretationContext");
        Object sic = getInterpretationContextMethod.invoke(micFirst);
        assertNotNull("SaxEventInterpretationContext must not be null", sic);
        assertTrue("InterpretationContext should be a SaxEventInterpretationContext",
                sic instanceof SaxEventInterpretationContext);

        // The interpreter context must be linked to the same Context we supplied
        SaxEventInterpretationContext saxCtx = (SaxEventInterpretationContext) sic;
        assertSame("InterpretationContext should use the configurator's Context",
                configurator.getContext(), saxCtx.getContext());

        // -----------------------------------------------------------------
        // Second call – should return the same cached instance
        // -----------------------------------------------------------------
        Object micSecond = invokeGetModelInterpretationContext(configurator);
        assertSame("Subsequent calls must return the same ModelInterpretationContext instance",
                micFirst, micSecond);
    }
}

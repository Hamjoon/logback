package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator} required for testing.
     * All abstract rule‑adding methods are overridden with no‑op implementations.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op
        }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) {
            // no‑op
        }

        @Override
        protected void addModelRules(RuleStore ruleStore) {
            // no‑op
        }
    }

    @Test
    public void testSanityCheck() throws Exception {
        // Arrange: a mock Model and a configurator with a fresh Context
        Model mockModel = Mockito.mock(Model.class);
        GenericXMLConfigurator configurator = new TestConfigurator();
        Context context = new ContextBase();
        configurator.setContext(context);

        // Act: invoke the protected sanityCheck method via reflection
        Method sanityCheckMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("sanityCheck", Model.class);
        sanityCheckMethod.setAccessible(true);
        sanityCheckMethod.invoke(configurator, mockModel);

        // Assert: the default implementation does nothing – no status messages should be recorded
        assertTrue("No status messages should be added by the default sanityCheck",
                context.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}

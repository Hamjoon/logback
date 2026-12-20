package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConverterMap;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_performCheck_3_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code performCheck} method
     * and provides no‑op implementations for the abstract methods of
     * {@link JoranConfiguratorBase}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no rules needed for this test
        }

        @Override
        protected void addInstanceConverterRules(ConverterMap converterMap) {
            // no converters needed for this test
        }

        public void callPerformCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // Arrange ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();
        Context mockContext = mock(Context.class);
        configurator.setContext(mockContext);

        Model mockModel = mock(Model.class);

        // Create a mock SanityChecker that also implements ContextAware
        SanityChecker sc = mock(SanityChecker.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        ContextAware scAsContextAware = (ContextAware) sc;

        // Act ----------------------------------------------------------------
        configurator.callPerformCheck(sc, mockModel);

        // Assert -------------------------------------------------------------
        // The sanity checker should have received the configurator's context
        verify(scAsContextAware, times(1)).setContext(mockContext);
        // The sanity checker should have been asked to check the supplied model
        verify(sc, times(1)).check(mockModel);
    }
}

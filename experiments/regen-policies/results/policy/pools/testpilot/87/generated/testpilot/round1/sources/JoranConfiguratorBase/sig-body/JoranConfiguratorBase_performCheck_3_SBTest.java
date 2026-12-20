package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_performCheck_3_SBTest {

    /**
     * A thin concrete subclass that exposes the protected {@code performCheck}
     * method for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void performCheckPublic(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // ----- arrange -------------------------------------------------------
        // mock Logback context
        Context mockContext = mock(Context.class);

        // configurator under test
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(mockContext);

        // a dummy model
        Model mockModel = mock(Model.class);

        // 1) sanity checker that also implements ContextAware
        SanityChecker scWithContext = mock(SanityChecker.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        ContextAware caWithContext = (ContextAware) scWithContext;

        // 2) sanity checker that does NOT implement ContextAware
        SanityChecker scWithoutContext = mock(SanityChecker.class);

        // ----- act -----------------------------------------------------------
        // invoke performCheck with the ContextAware checker
        configurator.performCheckPublic(scWithContext, mockModel);
        // invoke performCheck with the plain checker
        configurator.performCheckPublic(scWithoutContext, mockModel);

        // ----- assert ---------------------------------------------------------
        // verify that the ContextAware checker received the context
        verify(caWithContext, times(1)).setContext(mockContext);
        // verify that both checkers had their check(...) method called exactly once
        verify(scWithContext, times(1)).check(mockModel);
        verify(scWithoutContext, times(1)).check(mockModel);
        // ensure no other interactions occurred
        verifyNoMoreInteractions(caWithContext, scWithContext, scWithoutContext, mockContext, mockModel);
    }
}

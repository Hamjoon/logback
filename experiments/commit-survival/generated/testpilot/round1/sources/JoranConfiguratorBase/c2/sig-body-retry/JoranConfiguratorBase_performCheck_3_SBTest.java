package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;               // <-- fixed import
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_performCheck_3_SBTest {

    /**
     * Subclass that exposes the protected {@code performCheck} method for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void callPerformCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // Arrange
        Context context = mock(Context.class);
        Model model = mock(Model.class);

        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // -------------------------------------------------
        // 1) SanityChecker that also implements ContextAware
        // -------------------------------------------------
        SanityChecker checkerWithCA = mock(SanityChecker.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) checkerWithCA;

        // Act
        configurator.callPerformCheck(checkerWithCA, model);

        // Assert
        verify(ca, times(1)).setContext(context);
        verify(checkerWithCA, times(1)).check(model);
        verifyNoMoreInteractions(ca, checkerWithCA);

        // -------------------------------------------------
        // 2) SanityChecker that does NOT implement ContextAware
        // -------------------------------------------------
        SanityChecker checkerWithoutCA = mock(SanityChecker.class);

        // Act
        configurator.callPerformCheck(checkerWithoutCA, model);

        // Assert
        // No attempt to set context should happen (cannot verify directly,
        // just ensure that only check(model) was invoked)
        verify(checkerWithoutCA, times(1)).check(model);
        verifyNoMoreInteractions(checkerWithoutCA);
    }
}

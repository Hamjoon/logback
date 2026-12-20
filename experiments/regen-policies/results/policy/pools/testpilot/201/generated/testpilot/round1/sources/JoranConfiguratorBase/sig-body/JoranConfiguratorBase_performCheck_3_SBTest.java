package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_performCheck_3_SBTest {

    /**
     * Subclass that makes the protected {@code performCheck} method visible for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void exposePerformCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();

        // Mock a Context and inject it into the configurator (ContextAwareBase provides setContext)
        Context mockContext = mock(Context.class);
        configurator.setContext(mockContext);

        // Create a mock SanityChecker that also implements ContextAware
        SanityChecker mockChecker = mock(SanityChecker.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));

        // Model instance – the concrete content is irrelevant for this test
        Model model = new Model();

        // Act
        configurator.exposePerformCheck(mockChecker, model);

        // Assert
        // Verify that the checker received the configurator's context
        verify((ContextAware) mockChecker, times(1)).setContext(mockContext);
        // Verify that the check method was invoked with the supplied model
        verify(mockChecker, times(1)).check(model);
    }
}

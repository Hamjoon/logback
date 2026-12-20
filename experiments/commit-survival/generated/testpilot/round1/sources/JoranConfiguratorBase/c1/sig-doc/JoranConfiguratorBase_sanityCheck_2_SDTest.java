package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test verifies that the method executes without emitting any status messages when
 * the supplied model does not contain any illegal configuration (e.g. an appender within
 * another appender).
 */
public class JoranConfiguratorBase_sanityCheck_2_SDTest {

    /**
     * A thin subclass that makes {@code sanityCheck(Model)} visible for testing.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        void doSanityCheck(Model model) {
            // invoke the protected method from the superclass
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // --------------------------------------------------------------------
        // Arrange – create a configurator with a mocked Context/StatusManager
        // --------------------------------------------------------------------
        TestableJoranConfigurator configurator = new TestableJoranConfigurator();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        configurator.setContext(mockContext);

        // Use a simple, well‑formed model that should not trigger any sanity warnings.
        Model simpleModel = new ImportModel(); // an empty import model is sufficient

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        configurator.doSanityCheck(simpleModel);

        // --------------------------------------------------------------------
        // Assert – no status messages should have been added by the sanity checker
        // --------------------------------------------------------------------
        // The only sanity checker used by JoranConfiguratorBase is
        // AppenderWithinAppenderSanityChecker. It reports problems via the
        // context's StatusManager. For a model without nested appenders there
        // must be zero interactions.
        verify(mockStatusManager, never()).add(any());
        verify(mockStatusManager, never()).add(anyObject());
        // Also ensure that the AppenderWithinAppenderSanityChecker was actually
        // instantiated (indirectly) – we can verify that the context was queried.
        verify(mockContext, atLeastOnce()).getStatusManager();
    }
}

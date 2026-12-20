package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Unit test for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 *
 * The test verifies that the configurator forwards the supplied {@link Model}
 * to the {@link ConfigurationWatchListUtil} associated with its {@link Context}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SDTest {

    /**
     * A thin subclass that allows us to inject a mock {@link ConfigurationWatchListUtil}
     * into {@link GenericXMLConfigurator}. The original class obtains the util via a
     * static call to {@code ConfigurationWatchListUtil.getInstance(context)}; by
     * overriding the protected {@code getConfigurationWatchListUtil()} method we can
     * supply a mock and verify the interaction.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        private ConfigurationWatchListUtil cwuMock;

        void setConfigurationWatchListUtil(ConfigurationWatchListUtil cwuMock) {
            this.cwuMock = cwuMock;
        }

        @Override
        protected ConfigurationWatchListUtil getConfigurationWatchListUtil() {
            // The original implementation returns ConfigurationWatchListUtil.getInstance(context)
            // – we replace it with the mock supplied by the test.
            return cwuMock;
        }
    }

    @Test
    public void testRegisterSafeConfiguration() throws JoranException {
        // Arrange --------------------------------------------------------------
        // 1. Create a mock Model – the concrete type is irrelevant for this test.
        Model mockModel = Mockito.mock(Model.class);

        // 2. Create a mock ConfigurationWatchListUtil and verify later that it receives
        //    the model via its registerSafeConfiguration method.
        ConfigurationWatchListUtil cwuMock = Mockito.mock(ConfigurationWatchListUtil.class);

        // 3. Prepare a configurator instance with a real Context (required by the base class)
        //    and inject the mocked ConfigurationWatchListUtil.
        Context context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setConfigurationWatchListUtil(cwuMock);

        // Act ------------------------------------------------------------------
        configurator.registerSafeConfiguration(mockModel);

        // Assert ---------------------------------------------------------------
        // Verify that the configurator delegated the call to the util exactly once.
        verify(cwuMock, times(1)).registerSafeConfiguration(mockModel);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(cwuMock);
    }
}

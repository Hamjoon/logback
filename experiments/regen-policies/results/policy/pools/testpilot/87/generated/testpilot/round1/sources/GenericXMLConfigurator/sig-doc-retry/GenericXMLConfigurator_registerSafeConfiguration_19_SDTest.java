package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.MockedStatic;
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
     * Minimal concrete subclass of {@link GenericXMLConfigurator} that satisfies the
     * abstract contract. No additional behaviour is required for this test.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – the test does not need any implicit rule handling.
        }
    }

    @Test
    public void testRegisterSafeConfiguration() throws JoranException {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // 1. Mock Model – the concrete type is irrelevant for this test.
        Model mockModel = Mockito.mock(Model.class);

        // 2. Mock ConfigurationWatchListUtil – we will verify that it receives the model.
        ConfigurationWatchListUtil cwuMock = Mockito.mock(ConfigurationWatchListUtil.class);

        // 3. Real Context required by the base class.
        Context context = new ContextBase();

        // 4. Configurator instance with the real context.
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        // Stub the static factory method to return our mock.
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic =
                     mockStatic(ConfigurationWatchListUtil.class)) {

            mockedStatic.when(() -> ConfigurationWatchListUtil.getInstance(context))
                        .thenReturn(cwuMock);

            configurator.registerSafeConfiguration(mockModel);
        }

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Verify that the configurator delegated the call to the util exactly once.
        verify(cwuMock, times(1)).registerSafeConfiguration(mockModel);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(cwuMock);
    }
}

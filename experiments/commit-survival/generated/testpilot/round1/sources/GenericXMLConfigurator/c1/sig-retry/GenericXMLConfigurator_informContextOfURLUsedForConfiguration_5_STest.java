package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_STest {

    // The key used by Logback to store the configuration URL in the context.
    // Using the literal value avoids dependence on the exact constant name
    // which may vary between Logback versions.
    private static final String CONFIGURATION_URL_KEY = "configurationURL";

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        URL testUrl = new URL("file:/tmp/test.xml");

        // Act – non‑null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, testUrl);

        // Assert – the URL should be stored in the context under the proper key
        verify(mockContext, times(1))
                .putObject(CONFIGURATION_URL_KEY, testUrl);
        // No removal should have happened
        verify(mockContext, never()).removeObject(CONFIGURATION_URL_KEY);

        // Reset interactions for the next scenario
        reset(mockContext);

        // Act – null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, null);

        // Assert – the key should be removed from the context
        verify(mockContext, times(1))
                .removeObject(CONFIGURATION_URL_KEY);
        // No put should have happened
        verify(mockContext, never()).putObject(eq(CONFIGURATION_URL_KEY), any());
    }
}

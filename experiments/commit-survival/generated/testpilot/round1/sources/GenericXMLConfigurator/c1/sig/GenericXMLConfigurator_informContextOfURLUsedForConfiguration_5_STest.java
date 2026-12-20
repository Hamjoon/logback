package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_STest {

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        URL testUrl = new URL("file:/tmp/test.xml");

        // Act – non‑null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, testUrl);

        // Assert – the URL should be stored in the context under the proper key
        verify(mockContext, times(1))
                .putObject(CoreConstants.CONFIGURATION_URL_PROPERTY, testUrl);
        // No removal should have happened
        verify(mockContext, never()).removeObject(CoreConstants.CONFIGURATION_URL_PROPERTY);

        // Reset interactions for the next scenario
        reset(mockContext);

        // Act – null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, null);

        // Assert – the key should be removed from the context
        verify(mockContext, times(1))
                .removeObject(CoreConstants.CONFIGURATION_URL_PROPERTY);
        // No put should have happened
        verify(mockContext, never()).putObject(eq(CoreConstants.CONFIGURATION_URL_PROPERTY), any());
    }
}

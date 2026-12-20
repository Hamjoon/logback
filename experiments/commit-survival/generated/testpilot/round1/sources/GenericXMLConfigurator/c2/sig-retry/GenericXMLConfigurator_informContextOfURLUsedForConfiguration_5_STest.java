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
        URL configUrl = new URL("file:/tmp/logback-test.xml");

        // Act – first call with a non‑null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, configUrl);

        // Assert – the URL should be stored in the context under the proper key
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_FILE_PROPERTY, configUrl);
        verify(mockContext, never()).removeObject(CoreConstants.CONFIGURATION_FILE_PROPERTY);

        // Reset interactions to test the null‑URL branch
        reset(mockContext);

        // Act – second call with a null URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, null);

        // Assert – the property should be removed from the context
        verify(mockContext, times(1)).removeObject(CoreConstants.CONFIGURATION_FILE_PROPERTY);
        verify(mockContext, never()).putObject(anyString(), any());
    }
}

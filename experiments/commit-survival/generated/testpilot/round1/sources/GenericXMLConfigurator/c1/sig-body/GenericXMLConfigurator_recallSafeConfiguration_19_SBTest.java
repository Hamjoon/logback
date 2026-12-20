package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SBTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange – create a mock Context and a mock Model
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Stub the context to return the mock model for the safe‑configuration key
        Mockito.when(mockContext.getObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION))
               .thenReturn(mockModel);

        // Create the configurator and inject the mocked context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(mockContext);

        // Act – first recall should return the stored model
        Model firstRecall = configurator.recallSafeConfiguration();

        // Assert – the returned model is exactly the one we stored
        assertSame("recallSafeConfiguration should return the model stored in the context",
                   mockModel, firstRecall);

        // Arrange – change the stub so the context now returns null
        Mockito.when(mockContext.getObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION))
               .thenReturn(null);

        // Act – second recall should yield null
        Model secondRecall = configurator.recallSafeConfiguration();

        // Assert – null is returned when no safe configuration is present
        assertNull("recallSafeConfiguration should return null when no safe configuration is stored",
                   secondRecall);
    }
}

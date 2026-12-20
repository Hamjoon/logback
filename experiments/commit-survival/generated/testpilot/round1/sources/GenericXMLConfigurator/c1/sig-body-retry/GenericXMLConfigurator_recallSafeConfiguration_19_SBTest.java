package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SBTest {

    // The key used by GenericXMLConfigurator to store the safe configuration.
    // It is not visible (private) in the class, so we repeat the literal value here.
    private static final String SAFE_JORAN_CONFIGURATION = "SAFE_JORAN_CONFIGURATION";

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange – create a mock Context and a mock Model
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Stub the context to return the mock model for the safe‑configuration key
        Mockito.when(mockContext.getObject(SAFE_JORAN_CONFIGURATION))
               .thenReturn(mockModel);

        // Use a concrete subclass of GenericXMLConfigurator (JoranConfigurator)
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(mockContext);

        // Act – first recall should return the stored model
        Model firstRecall = configurator.recallSafeConfiguration();

        // Assert – the returned model is exactly the one we stored
        assertSame("recallSafeConfiguration should return the model stored in the context",
                   mockModel, firstRecall);

        // Arrange – change the stub so the context now returns null
        Mockito.when(mockContext.getObject(SAFE_JORAN_CONFIGURATION))
               .thenReturn(null);

        // Act – second recall should yield null
        Model secondRecall = configurator.recallSafeConfiguration();

        // Assert – null is returned when no safe configuration is present
        assertNull("recallSafeConfiguration should return null when no safe configuration is stored",
                   secondRecall);
    }
}

package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_processModel_15_STest {

    @Test
    public void testProcessModel() throws JoranException {
        // Arrange: create a configurator with a real context and spy on it
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(new ContextBase());

        GenericXMLConfigurator spy = Mockito.spy(configurator);

        // Act: invoke processModel with a null model (the edge‑case we want to verify)
        spy.processModel(null);

        // Assert: verify that an error was added and that the message mentions "null"
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(spy).addError(captor.capture());

        String errorMessage = captor.getValue();
        assertNotNull("Error message should not be null", errorMessage);
        assertTrue("Error message should mention 'null' model",
                errorMessage.toLowerCase().contains("null"));
    }
}

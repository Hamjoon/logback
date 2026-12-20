package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_processModel_15_STest {

    @Test
    public void testProcessModel() throws JoranException {
        // Arrange: create a mock of the abstract configurator that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(
                GenericXMLConfigurator.class,
                Mockito.CALLS_REAL_METHODS);

        // the configurator needs a context to work correctly
        configurator.setContext(new ContextBase());

        // Act: invoke processModel with a null model (the edge‑case we want to verify)
        configurator.processModel(null);

        // Assert: verify that an error was added and that the message mentions "null"
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(configurator).addError(captor.capture());

        String errorMessage = captor.getValue();
        assertNotNull("Error message should not be null", errorMessage);
        assertTrue("Error message should mention 'null' model",
                errorMessage.toLowerCase().contains("null"));
    }
}

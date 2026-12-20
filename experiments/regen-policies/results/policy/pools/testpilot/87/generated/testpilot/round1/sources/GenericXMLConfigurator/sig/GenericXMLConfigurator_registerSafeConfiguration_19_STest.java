package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_19_STest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange – create a configurator with a dummy context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Arrange – mock a Model that returns a concrete DefaultNestedComponentRegistry
        Model mockModel = Mockito.mock(Model.class);
        DefaultNestedComponentRegistry expectedRegistry = new DefaultNestedComponentRegistry();
        Mockito.when(mockModel.getNestedComponentRegistry()).thenReturn(expectedRegistry);

        // Act – register the safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Assert – the configurator must have stored the model
        Field modelField = GenericXMLConfigurator.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object actualModel = modelField.get(configurator);
        assertSame("The model should be stored inside the configurator", mockModel, actualModel);

        // Assert – the configurator must have stored the nested component registry from the model
        Field registryField = GenericXMLConfigurator.class.getDeclaredField("nestedComponentRegistry");
        registryField.setAccessible(true);
        Object actualRegistry = registryField.get(configurator);
        assertSame("The nested component registry should be stored inside the configurator",
                expectedRegistry, actualRegistry);
    }
}

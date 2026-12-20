package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SDTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the interpreter and its interpretation context.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        InterpretationContext mockContext = Mockito.mock(InterpretationContext.class);
        Mockito.when(mockInterpreter.getInterpretationContext()).thenReturn(mockContext);

        // Create a concrete instance of the abstract configurator.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected SaxEventInterpreter buildInterpreter() {
                // Not used in this test – we inject a mock via reflection.
                return null;
            }
        };

        // Inject the mock interpreter into the configurator via reflection.
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("interpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, mockInterpreter);

        // Dummy model to be registered as a safe configuration point.
        Model dummyModel = new Model();

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        configurator.registerSafeConfiguration(dummyModel);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Verify that the interpreter's interpretation context received the call.
        Mockito.verify(mockContext).registerSafeConfiguration(dummyModel);
    }
}

package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SDTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a mock interpreter that will receive the registration call.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create a mock Model – the actual content is irrelevant for this test.
        Model mockModel = Mockito.mock(Model.class);

        // Instantiate the configurator and inject the mock interpreter via reflection.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        // The field name in GenericXMLConfigurator that holds the interpreter is
        // "interpreter".  It is private, so we make it accessible.
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("interpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, mockInterpreter);

        // Act ----------------------------------------------------------------
        configurator.registerSafeConfiguration(mockModel);

        // Assert -------------------------------------------------------------
        // Verify that the configurator delegated the call to the interpreter.
        Mockito.verify(mockInterpreter, Mockito.times(1))
               .registerSafeConfiguration(Mockito.same(mockModel));
    }
}

package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SDTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a mock Model – the actual content is irrelevant for this test.
        Model mockModel = Mockito.mock(Model.class);

        // Create a concrete instance of the abstract configurator.
        // All abstract methods are implemented with no‑op bodies because they are
        // not needed for the behaviour under test.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected void buildInterpreter() {
                // No interpreter required for this test.
            }
        };

        // Act ----------------------------------------------------------------
        configurator.registerSafeConfiguration(mockModel);

        // Assert -------------------------------------------------------------
        // The configurator should store the supplied model in a private field
        // of type Model.  We locate that field via reflection and verify that it
        // contains the exact same instance we passed in.
        Field modelField = null;
        for (Field f : GenericXMLConfigurator.class.getDeclaredFields()) {
            if (Model.class.isAssignableFrom(f.getType())) {
                modelField = f;
                break;
            }
        }
        assertNotNull("GenericXMLConfigurator should have a Model field to store the safe configuration", modelField);
        modelField.setAccessible(true);
        Object storedModel = modelField.get(configurator);
        assertSame("The safe configuration model should be stored unchanged", mockModel, storedModel);
    }
}

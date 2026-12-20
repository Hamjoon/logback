package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ImportModelHandler#getSupportedModelClass()}.
 */
public class ImportModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // ImportModelHandler requires a Context instance in its constructor.
        ContextBase context = new ContextBase();
        ImportModelHandler handler = new ImportModelHandler(context);

        Class<?> supportedClass = handler.getSupportedModelClass();

        // The handler must report ImportModel.class as the supported model type.
        assertEquals("Supported model class should be ImportModel.class",
                     ImportModel.class, supportedClass);

        // Additional Hamcrest assertion for readability.
        assertThat(supportedClass, Matchers.sameInstance(ImportModel.class));
    }
}

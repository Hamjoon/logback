package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#getSupportedModelClass()}.
 */
public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (the handler requires it in its constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);
        Class<? extends SequenceNumberGeneratorModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly SequenceNumberGeneratorModel.class
        assertNotNull("Supported model class should not be null", supportedClass);
        assertThat(supportedClass, is(SequenceNumberGeneratorModel.class));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerModelHandler#getSupportedModelClass()}.
 */
public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        Class<StatusListenerModel> result = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly StatusListenerModel.class
        assertThat("Supported model class should be StatusListenerModel.class",
                result, is(StatusListenerModel.class));
    }
}

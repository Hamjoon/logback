package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderRefDependencyAnalyser#getSupportedModelClass()}.
 */
public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the analyser's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the analyser and invoke the method under test
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mockContext);
        Class<?> result = analyser.getSupportedModelClass();

        // Assert: the returned class must be exactly AppenderRefModel.class
        assertEquals("The supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, result);
    }
}

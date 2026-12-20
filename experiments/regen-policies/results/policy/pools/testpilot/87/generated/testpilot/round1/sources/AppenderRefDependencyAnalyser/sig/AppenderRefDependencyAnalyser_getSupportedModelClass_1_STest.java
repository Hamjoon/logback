package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderRefDependencyAnalyser#getSupportedModelClass()}.
 */
public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method for testing.
     */
    private static class TestAnalyser extends AppenderRefDependencyAnalyser {
        TestAnalyser(Context context) {
            super(context);
        }

        Class<AppenderRefModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (the analyser needs it for construction)
        Context mockContext = Mockito.mock(Context.class);
        TestAnalyser analyser = new TestAnalyser(mockContext);

        // Act: invoke the method under test via the exposing wrapper
        Class<AppenderRefModel> result = analyser.exposeGetSupportedModelClass();

        // Assert: the returned class must be exactly AppenderRefModel.class
        assertEquals("AppenderRefDependencyAnalyser should support AppenderRefModel",
                     AppenderRefModel.class, result);
    }
}

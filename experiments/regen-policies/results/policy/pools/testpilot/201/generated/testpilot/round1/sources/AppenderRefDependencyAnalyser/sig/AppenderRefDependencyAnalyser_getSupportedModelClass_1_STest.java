package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AppenderRefDependencyAnalyser#getSupportedModelClass()}.
 */
public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_STest {

    /**
     * Verifies that the analyser reports {@link AppenderRefModel} as the
     * supported model class.
     */
    @Test
    public void testGetSupportedModelClass() {
        // Mock the Context required by the analyser's constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Subclass the analyser to expose the protected method as public.
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mockContext) {
            @Override
            public Class<AppenderRefModel> getSupportedModelClass() {
                // Call the original protected implementation.
                return super.getSupportedModelClass();
            }
        };

        // Invoke the now‑public method and assert the expected class.
        Class<?> supportedClass = analyser.getSupportedModelClass();
        assertEquals("AppenderRefDependencyAnalyser should support AppenderRefModel",
                AppenderRefModel.class, supportedClass);
    }
}

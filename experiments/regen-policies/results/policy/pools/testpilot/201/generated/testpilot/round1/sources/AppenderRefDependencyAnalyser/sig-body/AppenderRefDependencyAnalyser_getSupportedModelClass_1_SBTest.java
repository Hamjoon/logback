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

    /**
     * A thin concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method as a public one so that it can be invoked from the test.
     */
    private static class TestAnalyser extends AppenderRefDependencyAnalyser {
        TestAnalyser(Context context) {
            super(context);
        }

        public Class<AppenderRefModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (the analyser needs a Context in its constructor)
        Context mockContext = Mockito.mock(Context.class);
        TestAnalyser analyser = new TestAnalyser(mockContext);

        // Act: invoke the method under test
        Class<AppenderRefModel> supportedClass = analyser.exposeGetSupportedModelClass();

        // Assert: the returned class must be AppenderRefModel.class
        assertEquals("AppenderRefDependencyAnalyser should support AppenderRefModel",
                AppenderRefModel.class, supportedClass);
    }
}

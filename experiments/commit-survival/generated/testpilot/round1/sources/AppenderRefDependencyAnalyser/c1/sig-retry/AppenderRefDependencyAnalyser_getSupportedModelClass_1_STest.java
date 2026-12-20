package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the analyser's constructor)
        ContextBase context = new ContextBase();

        // Create the analyser with the required Context
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<AppenderRefModel> supportedClass = analyser.getSupportedModelClass();

        // Assert: the returned class should be exactly AppenderRefModel.class
        assertEquals("The supported model class should be AppenderRefModel",
                AppenderRefModel.class, supportedClass);
        // Additionally, verify with a Hamcrest matcher for completeness
        assertThat(supportedClass, sameInstance(AppenderRefModel.class));
    }
}

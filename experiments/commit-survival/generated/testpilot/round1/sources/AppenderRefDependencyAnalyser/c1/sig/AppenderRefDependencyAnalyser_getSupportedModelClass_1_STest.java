package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the analyser.
        // If the class were abstract we could use an anonymous subclass, but it is concrete.
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();

        // Act: invoke the protected method (accessible because the test resides in the same package).
        Class<AppenderRefModel> supportedClass = analyser.getSupportedModelClass();

        // Assert: the returned class should be exactly AppenderRefModel.class.
        assertEquals("The supported model class should be AppenderRefModel", AppenderRefModel.class, supportedClass);
        // Additionally, verify with a Hamcrest matcher for completeness.
        assertThat(supportedClass, Matchers.sameInstance(AppenderRefModel.class));
    }
}

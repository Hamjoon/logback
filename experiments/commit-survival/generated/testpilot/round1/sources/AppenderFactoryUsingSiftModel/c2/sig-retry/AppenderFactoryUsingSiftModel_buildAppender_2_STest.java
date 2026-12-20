package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_STest {

    @Test
    public void testBuildAppender() {
        // Arrange – create a minimal SiftModel containing a single ConsoleAppender definition
        SiftModel siftModel = new SiftModel();

        AppenderModel appenderModel = new AppenderModel();
        // The name of the appender will be composed of a fixed prefix and the discriminating value
        String discriminatingValue = "myValue";
        String appenderName = "APP-" + discriminatingValue;
        appenderModel.setName(appenderName);
        // Use the fully‑qualified class name of a concrete appender that Logback can instantiate
        appenderModel.setClassName(ConsoleAppender.class.getName());

        // Add the appender model to the sift model
        siftModel.addAppender(appenderModel);

        // A real Context (ContextBase) is sufficient for this test
        Context context = new ContextBase();

        // ModelInterpretationContext is required by the factory constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // The factory under test – the third argument is the key used for discrimination (any non‑null value works)
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, siftModel, "someKey");

        // Act – build the appender for the given discriminating value
        Appender<?> appender = factory.buildAppender(context, discriminatingValue);

        // Assert – the appender should be created, have the expected name and be of the right type
        assertNotNull("Appender should not be null", appender);
        assertEquals("Appender name should match the model definition", appenderName, appender.getName());
        assertTrue("Appender should be an instance of ConsoleAppender", appender instanceof ConsoleAppender);
    }
}

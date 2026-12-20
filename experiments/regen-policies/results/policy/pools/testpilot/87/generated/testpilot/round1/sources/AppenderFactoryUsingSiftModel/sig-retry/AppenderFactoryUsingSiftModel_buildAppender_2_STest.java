package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_STest {

    @Test
    public void testBuildAppender() throws JoranException {
        // ------------------------------------------------------------
        // Arrange – create a minimal SiftModel that defines a ConsoleAppender
        // ------------------------------------------------------------
        SiftModel siftModel = new SiftModel();

        // The appender name may contain a %s placeholder that will be replaced
        // by the discriminating value supplied to buildAppender().
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setName("TEST-%s");                     // placeholder for discriminating value
        appenderModel.setClassName(ConsoleAppender.class.getName());

        // Attach the appender model to the sift model
        siftModel.setAppenderModel(appenderModel);

        // ------------------------------------------------------------
        // Arrange – create the factory that will build the appender
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // ModelInterpretationContext is required by the factory constructor
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(context);

        // The third argument is the discriminating key (its actual value is irrelevant for this test)
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, siftModel, "dummyKey");

        // ------------------------------------------------------------
        // Act – build the appender for a specific discriminating value
        // ------------------------------------------------------------
        String discriminatingValue = "myValue";
        Appender<?> appender = factory.buildAppender(context, discriminatingValue);

        // ------------------------------------------------------------
        // Assert – the appender is correctly instantiated and configured
        // ------------------------------------------------------------
        assertNotNull("Appender should not be null", appender);
        // The name should have the placeholder replaced with the discriminating value
        assertEquals("Appender name should be interpolated with discriminating value",
                "TEST-" + discriminatingValue, appender.getName());
        // The concrete type should be ConsoleAppender (as declared in the model)
        assertThat(appender, instanceOf(ConsoleAppender.class));
        // The appender's context must be the one we supplied
        assertSame("Appender's context must be the supplied context", context, appender.getContext());
    }
}

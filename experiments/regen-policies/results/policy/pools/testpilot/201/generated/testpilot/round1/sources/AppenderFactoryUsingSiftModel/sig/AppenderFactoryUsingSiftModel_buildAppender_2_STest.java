package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderFactoryUsingSiftModel#buildAppender(Context, String)}.
 */
public class AppenderFactoryUsingSiftModel_buildAppender_2_STest {

    /**
     * A minimal appender implementation used only for the purpose of this test.
     */
    public static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testBuildAppender() throws JoranException {
        // -----------------------------------------------------------------
        // 1. Build a simple SiftModel that contains a single <appender> element
        //    pointing to the TestAppender class defined above.
        // -----------------------------------------------------------------
        SiftModel siftModel = new SiftModel();

        AppenderModel appenderModel = new AppenderModel();
        // The name attribute is required by the model – we give it a placeholder.
        appenderModel.setName("placeholder");
        // Tell the model which concrete Appender class to instantiate.
        appenderModel.setClazz(TestAppender.class.getName());

        // Attach the appender model to the sift model.
        siftModel.addChild(appenderModel);

        // -----------------------------------------------------------------
        // 2. Create the factory and inject the model.
        // -----------------------------------------------------------------
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();
        // The public setter is available in Logback 1.2+; if it were not,
        // reflection could be used, but the setter keeps the test simple.
        factory.setSiftModel(siftModel);

        // -----------------------------------------------------------------
        // 3. Mock a Context – the factory only forwards it to the
        //    ModelInterpretationContext, no further interaction is required.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        String discriminatingValue = "myValue";
        Appender<?> appender = factory.buildAppender(mockContext, discriminatingValue);

        // -----------------------------------------------------------------
        // 5. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be an instance of TestAppender",
                appender instanceof TestAppender);
        // The factory sets the appender's name to the discriminating value.
        assertEquals("Appender name should be the discriminating value",
                discriminatingValue, appender.getName());
        // The appender should have been started by the factory.
        assertTrue("Appender should be started", appender.isStarted());
    }
}

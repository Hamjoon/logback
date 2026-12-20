package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests {@link AppenderFactoryUsingSiftModel#buildAppender(Context, String)}.
 */
public class AppenderFactoryUsingSiftModel_buildAppender_2_STest {

    @Test
    public void testBuildAppender() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a real Context (using the default implementation)
        // ------------------------------------------------------------
        Context context = new ch.qos.logback.core.ContextBase();

        // ------------------------------------------------------------
        // 2. Build a minimal SiftModel that contains a ConsoleAppender
        // ------------------------------------------------------------
        SiftModel siftModel = new SiftModel();

        AppenderModel appenderModel = new AppenderModel();
        // The fully‑qualified class name of the appender we want to create
        appenderModel.setClassName(ConsoleAppender.class.getName());
        // Give the appender a base name – the factory will later combine it
        // with the discriminating value.
        appenderModel.setName("TEST-APPENDER");

        // Attach the appender model to the sift model
        siftModel.addAppenderModel(appenderModel);

        // ------------------------------------------------------------
        // 3. Create the factory and inject the SiftModel via reflection
        // ------------------------------------------------------------
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // The field that holds the model is private; we set it reflectively.
        Field modelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        modelField.setAccessible(true);
        modelField.set(factory, siftModel);

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        String discriminatingValue = "myKey";
        Appender<?> appender = factory.buildAppender(context, discriminatingValue);

        // ------------------------------------------------------------
        // 5. Verify the result
        // ------------------------------------------------------------
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be a ConsoleAppender",
                appender instanceof ConsoleAppender);
        // The factory should have set the same context we passed in
        assertSame("Appender's context must be the supplied context", context, appender.getContext());

        // The name of the created appender is expected to be the base name
        // followed by a dash and the discriminating value (this is the
        // behaviour of AppenderFactoryUsingSiftModel in Logback).
        String expectedName = "TEST-APPENDER-" + discriminatingValue;
        assertEquals("Appender name should incorporate discriminating value",
                expectedName, appender.getName());
    }
}

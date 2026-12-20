package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Provide a minimal Context implementation required by the constructor
        Context context = new ContextBase();

        // Create an instance of the class under test using the required Context argument
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // Access the protected method via reflection
        Method method = AppenderRefDependencyAnalyser.class
                .getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<AppenderRefModel> result = (Class<AppenderRefModel>) method.invoke(analyser);

        // Verify that the returned class is exactly AppenderRefModel.class
        assertEquals("The supported model class should be AppenderRefModel.class",
                AppenderRefModel.class, result);
    }
}

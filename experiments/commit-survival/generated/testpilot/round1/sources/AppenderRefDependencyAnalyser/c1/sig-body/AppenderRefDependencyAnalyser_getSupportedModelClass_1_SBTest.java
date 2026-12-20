package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();

        // Use reflection to access the protected method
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

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_getSupportedModelClass_1_STest {

    // Subclass that makes the protected method accessible
    private static class TestAnalyser extends AppenderRefDependencyAnalyser {
        public Class<AppenderRefModel> publicGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestAnalyser analyser = new TestAnalyser();
        Class<AppenderRefModel> supportedClass = analyser.publicGetSupportedModelClass();
        assertEquals("The supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, supportedClass);
    }
}

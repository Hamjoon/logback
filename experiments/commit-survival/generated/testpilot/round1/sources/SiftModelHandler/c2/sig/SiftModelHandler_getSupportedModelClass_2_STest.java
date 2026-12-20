package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code getSupportedModelClass()}
     * method as public so it can be exercised from the test.
     */
    private static class TestableHandler extends SiftModelHandler {
        public Class<SiftModel> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableHandler handler = new TestableHandler();

        // Invoke the method under test
        Class<SiftModel> supportedClass = handler.getSupportedModelClassPublic();

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                     SiftModel.class, supportedClass);

        // Additionally, ensure the returned class is a subclass of Model (sanity check)
        assertTrue("SiftModel should be assignable to Model",
                   Model.class.isAssignableFrom(supportedClass));
    }
}

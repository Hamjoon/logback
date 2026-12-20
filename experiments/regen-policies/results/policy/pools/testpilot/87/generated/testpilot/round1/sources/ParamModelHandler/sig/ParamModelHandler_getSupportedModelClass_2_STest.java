package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a concrete subclass to expose the protected method
        ParamModelHandler handler = new ParamModelHandler() {
            // expose the protected method via a public wrapper
            public Class<ParamModel> exposeSupportedModelClass() {
                return super.getSupportedModelClass();
            }
        };

        Class<ParamModel> expected = ParamModel.class;
        Class<ParamModel> actual = ((ParamModelHandler) handler).getClass()
                .cast(handler)
                .exposeSupportedModelClass();

        assertEquals("ParamModelHandler should support ParamModel class", expected, actual);
    }
}

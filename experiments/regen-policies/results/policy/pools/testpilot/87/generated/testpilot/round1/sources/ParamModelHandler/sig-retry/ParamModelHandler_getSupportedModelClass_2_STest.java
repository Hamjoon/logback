package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_STest {

    /**
     * Concrete subclass that simply forwards the protected {@code getSupportedModelClass}
     * method via a public wrapper. The constructor supplies {@code null} for the required
     * {@code Context} and {@code BeanDescriptionCache} arguments – they are not used by the
     * method under test.
     */
    private static class TestHandler extends ParamModelHandler {
        TestHandler() {
            super((Context) null, (BeanDescriptionCache) null);
        }

        public Class<ParamModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();

        Class<ParamModel> expected = ParamModel.class;
        Class<ParamModel> actual   = handler.exposeSupportedModelClass();

        assertEquals("ParamModelHandler should support ParamModel class", expected, actual);
    }
}

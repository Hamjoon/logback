package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * accessible for testing. The required {@code Context} and {@code BeanDescriptionCache}
     * arguments are supplied as {@code null} because the method under test does not
     * depend on them.
     */
    private static class TestableParamModelHandler extends ParamModelHandler {
        public TestableParamModelHandler() {
            super(null, null);
        }

        public Class<?> exposeGetSupportedModelClass() {
            // call the protected method from the superclass
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableParamModelHandler handler = new TestableParamModelHandler();

        Class<?> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler must report {@link ParamModel}.class as the supported model class.
        assertEquals("ParamModelHandler should support ParamModel.class",
                ParamModel.class, supportedClass);

        // Additionally, verify that the returned class is indeed assignable to ParamModel.
        assertTrue("Returned class should be assignable to ParamModel",
                ParamModel.class.isAssignableFrom(supportedClass));
    }
}

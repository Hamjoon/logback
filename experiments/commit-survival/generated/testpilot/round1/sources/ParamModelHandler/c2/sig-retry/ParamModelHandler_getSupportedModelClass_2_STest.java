package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ParamModelHandler#getSupportedModelClass()}.
 */
public class ParamModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // ParamModelHandler#getSupportedModelClass() is protected, so we use an
        // anonymous subclass to gain access. The constructor requires a Context
        // and a BeanDescriptionCache, which we provide using concrete implementations.
        ParamModelHandler handler = new ParamModelHandler(new ContextBase(),
                                                          new BeanDescriptionCache()) {
            // no additional behaviour needed
        };

        Class<?> supportedClass = handler.getSupportedModelClass();

        // The method should return the exact ParamModel class.
        assertEquals("Supported model class should be ParamModel.class",
                ParamModel.class, supportedClass);

        // Additionally verify with a Hamcrest matcher for readability.
        assertThat(supportedClass, Matchers.sameInstance(ParamModel.class));
    }
}

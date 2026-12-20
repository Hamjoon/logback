package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.assertNotNull;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link GenericXMLConfigurator}. The test creates a concrete subclass that
 * exposes the method, invokes it via reflection with a real {@code DefaultProcessor}
 * instance and then verifies that a known model‑handler association (for
 * {@code ConfigurationModel}) has been registered.
 *
 * <p>This version avoids compile‑time dependencies on {@code DefaultProcessor},
 * {@code ModelInterpretationContext} and {@code ConfigurationModel} by using
 * reflection, because those classes are not available on the test classpath.</p>
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_17_SBTest {

    /**
     * Concrete subclass that makes the protected method public for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        // No additional implementation needed – we will invoke the protected
        // method via reflection.
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock Context and a DefaultProcessor instance.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // Load the classes that are not on the compile‑time classpath.
        Class<?> defaultProcessorClass = Class.forName("ch.qos.logback.core.joran.spi.DefaultProcessor");
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        Class<?> configurationModelClass = Class.forName("ch.qos.logback.core.model.ConfigurationModel");

        // Instantiate DefaultProcessor via reflection.
        Constructor<?> dpCtor = defaultProcessorClass.getConstructor(Context.class);
        Object defaultProcessor = dpCtor.newInstance(mockContext);

        // --------------------------------------------------------------------
        // Act – invoke the protected method via reflection.
        // --------------------------------------------------------------------
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();

        Method addMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("addModelHandlerAssociations", defaultProcessorClass);
        addMethod.setAccessible(true);
        addMethod.invoke(configurator, defaultProcessor);

        // --------------------------------------------------------------------
        // Assert – the ModelInterpretationContext should now contain a handler
        // for ConfigurationModel.
        // --------------------------------------------------------------------
        Method getMicMethod = defaultProcessorClass.getMethod("getModelInterpretationContext");
        Object mic = getMicMethod.invoke(defaultProcessor);
        assertNotNull("ModelInterpretationContext must not be null", mic);

        Method getHandlerMethod = micClass.getMethod("getModelHandler", Class.class);
        Object handler = getHandlerMethod.invoke(mic, configurationModelClass);
        assertNotNull(
                "Handler for ConfigurationModel should be registered after addModelHandlerAssociations",
                handler);
    }
}

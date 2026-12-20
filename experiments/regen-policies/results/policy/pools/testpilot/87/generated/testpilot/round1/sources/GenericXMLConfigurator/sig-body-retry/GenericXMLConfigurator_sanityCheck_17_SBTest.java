package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code GenericXMLConfigurator#sanityCheck(Model)} method.
 *
 * The original test tried to import {@code ch.qos.logback.core.joran.spi.Model},
 * but that type is package‑private in the version of Logback used for the
 * kata, which makes it impossible to reference it directly.  To keep the test
 * compile‑time safe we use reflection and a dynamic proxy that implements the
 * (non‑public) {@code Model} interface at runtime.
 */
public class GenericXMLConfigurator_sanityCheck_17_SBTest {

    /**
     * Sub‑class that makes the protected {@code sanityCheck} method visible for the test.
     * We do **not** declare the method with a {@code Model} parameter (which we cannot
     * reference) – instead we will invoke the original protected method via reflection.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        // No additional code needed; we will call the protected method via reflection.
    }

    @Test
    public void testSanityCheck() throws Exception {
        // Arrange – a context to capture status messages
        ContextBase context = new ContextBase();

        // The configurator under test
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // --------------------------------------------------------------------
        // Build a proxy that implements the (package‑private) Model interface.
        // The proxy only needs to supply the methods that {@code sanityCheck}
        // touches – in practice that is {@code getObject()}.
        // --------------------------------------------------------------------
        final String wrongRoot = "not-" + CoreConstants.CONFIGURATION_TAG;

        // Load the Model interface via reflection (it is not public)
        Class<?> modelClass = Class.forName("ch.qos.logback.core.joran.spi.Model");

        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();

                // The only method that influences the outcome of sanityCheck
                if ("getObject".equals(name)) {
                    return wrongRoot;
                }

                // Provide harmless defaults for the other methods of the interface
                if ("setObject".equals(name) ||
                    "setElementPath".equals(name) ||
                    "setModelParent".equals(name) ||
                    "addChild".equals(name) ||
                    "addModelChild".equals(name) ||
                    "setModelChildren".equals(name)) {
                    return null; // void methods – ignore
                }

                if ("getElementPath".equals(name) ||
                    "getModelParent".equals(name)) {
                    return null;
                }

                if ("getModelChildren".equals(name)) {
                    return Collections.emptyList();
                }

                // Any unexpected method – return null
                return null;
            }
        };

        Object modelProxy = Proxy.newProxyInstance(
                modelClass.getClassLoader(),
                new Class<?>[]{modelClass},
                handler);

        // --------------------------------------------------------------------
        // Invoke the protected sanityCheck method via reflection.
        // --------------------------------------------------------------------
        Method sanityCheckMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("sanityCheck", modelClass);
        sanityCheckMethod.setAccessible(true);
        sanityCheckMethod.invoke(configurator, modelProxy);

        // Assert – an ERROR status should have been added to the context
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        assertEquals(Status.ERROR, highestLevel);
    }
}

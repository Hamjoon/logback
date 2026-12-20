package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ContextUtil_addGroovyPackages_4_SBTest {

    /**
     * Creates a very small {@link Context} implementation using a dynamic proxy.
     * All methods simply return {@code null} (or the default primitive value) because
     * {@link ContextUtil#addGroovyPackages(List)} does not interact with the context.
     */
    private static Context createDummyContext() {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                Class<?> ret = method.getReturnType();
                if (!ret.isPrimitive()) {
                    return null;
                }
                // primitive defaults
                if (ret == boolean.class) return false;
                if (ret == byte.class)    return (byte) 0;
                if (ret == short.class)   return (short) 0;
                if (ret == int.class)     return 0;
                if (ret == long.class)    return 0L;
                if (ret == float.class)   return 0f;
                if (ret == double.class)  return 0d;
                if (ret == char.class)    return '\0';
                return null;
            }
        };
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                handler);
    }

    @Test
    public void testAddGroovyPackages() throws Exception {
        // Arrange: create a fresh ContextUtil with a dummy Context and an empty list
        Context dummyContext = createDummyContext();
        ContextUtil util = new ContextUtil(dummyContext);
        List<String> packages = new ArrayList<>();

        // Act: invoke the method under test
        util.addGroovyPackages(packages);

        // Assert: the list must contain the Groovy runtime package constant
        // The constant is defined inside ContextUtil as GROOVY_RUNTIME_PACKAGE.
        Field constField = ContextUtil.class.getDeclaredField("GROOVY_RUNTIME_PACKAGE");
        constField.setAccessible(true);
        String expectedPackage = (String) constField.get(null); // static field, instance = null

        assertEquals("Exactly one package should have been added", 1, packages.size());
        assertTrue("The added package should be the Groovy runtime package",
                packages.contains(expectedPackage));
    }
}

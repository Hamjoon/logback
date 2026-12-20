package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setKeyManagerFactory_9_SDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // Arrange: inject a mock Context into the bean via reflection
        Context mockContext = mock(Context.class);
        // The 'context' field is declared in ContextAwareBase, the superclass of SSLContextFactoryBean
        Field ctxField = findFieldInHierarchy(sslBean.getClass(), "context");
        ctxField.setAccessible(true);
        ctxField.set(sslBean, mockContext);

        // Arrange: create a mock KeyManagerFactoryFactoryBean
        KeyManagerFactoryFactoryBean mockKeyMgrFactory = mock(KeyManagerFactoryFactoryBean.class);

        // Act: invoke the method under test
        sslBean.setKeyManagerFactory(mockKeyMgrFactory);

        // Assert: the internal field 'keyManagerFactory' must be set to the mock instance
        Field kmfField = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        kmfField.setAccessible(true);
        Object actualKmf = kmfField.get(sslBean);
        assertSame("The keyManagerFactory field should reference the supplied bean",
                mockKeyMgrFactory, actualKmf);

        // Assert: the mock key manager factory should have received the same context
        // (the 'context' field is defined in ContextAwareBase, the superclass of the mock)
        Field mockCtxField = findFieldInHierarchy(mockKeyMgrFactory.getClass(), "context");
        mockCtxField.setAccessible(true);
        Object actualCtx = mockCtxField.get(mockKeyMgrFactory);
        assertSame("The key manager factory should have been given the bean's context",
                mockContext, actualCtx);
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /**
     * Recursively searches the class hierarchy for a field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    // -------------------------------------------------------------------------
    // Mockito static import workaround (kept inside the class to avoid extra imports)
    // -------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static <T> T mock(Class<T> classToMock) {
        return org.mockito.Mockito.mock(classToMock);
    }
}

package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#getObjClass()}.
 */
public class PropertySetter_getObjClass_4_STest {

    /**
     * Verify that {@code getObjClass()} returns the exact runtime class of the
     * target object supplied to the {@link PropertySetter} constructor.
     */
    @Test
    public void testGetObjClass() {
        // Arrange: a simple bean and a mocked Context (the Context is not used by getObjClass)
        class SimpleBean {
            // no fields needed – we only care about the class object
        }
        SimpleBean bean = new SimpleBean();
        Context mockContext = Mockito.mock(Context.class);

        // Act: create the PropertySetter and query its object class
        PropertySetter setter = new PropertySetter(bean, mockContext);
        Class<?> resultClass = setter.getObjClass();

        // Assert: the returned class must be the exact runtime class of the bean
        assertNotNull("getObjClass() should never return null for a non‑null target", resultClass);
        assertEquals("The class returned by getObjClass() must match the bean's class",
                SimpleBean.class, resultClass);
    }
}

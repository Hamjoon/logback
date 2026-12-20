package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SiftAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("key")).thenReturn("myKey");
        Mockito.when(attrs.getValue("defaultValue")).thenReturn("myDefault");

        // Act – invoke the protected method (package‑private access is allowed)
        SiftAction action = new SiftAction();
        Model model = action.buildCurrentModel(ctx, "sift", attrs);

        // Assert – the returned model must be a SiftModel with the expected state
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SiftModel", model instanceof SiftModel);
        SiftModel siftModel = (SiftModel) model;

        // Use reflection to read the values.  The fields may be private or may be
        // defined in a superclass, so we first try the public getters (if they exist)
        // and fall back to direct field access.
        String key = invokeGetterIfExists(siftModel, "getKey");
        if (key == null) {
            // fallback to field access
            key = (String) getDeclaredFieldValue(siftModel, "key");
        }
        assertEquals("myKey", key);

        String defaultValue = invokeGetterIfExists(siftModel, "getDefaultValue");
        if (defaultValue == null) {
            // fallback to field access
            defaultValue = (String) getDeclaredFieldValue(siftModel, "defaultValue");
        }
        assertEquals("myDefault", defaultValue);
    }

    /**
     * Tries to invoke a no‑arg getter method with the given name.
     * Returns {@code null} if the method does not exist or cannot be invoked.
     */
    private static String invokeGetterIfExists(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            Object result = m.invoke(target);
            return result == null ? null : result.toString();
        } catch (NoSuchMethodException e) {
            // method not present – caller will try field access
            return null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getter " + methodName, e);
        }
    }

    /**
     * Retrieves the value of a declared field (including private fields) from the given object.
     */
    private static Object getDeclaredFieldValue(Object target, String fieldName) {
        try {
            // Walk the class hierarchy to find the field (it might be declared in a superclass)
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        } catch (Exception e) {
            throw new RuntimeException("Failed to read field " + fieldName, e);
        }
    }
}

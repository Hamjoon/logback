package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionFactory_create_Test {

    /**
     * Mocked Logback context – only needed to satisfy the constructor.
     */
    @Mock
    static Context mockContext;

    /**
     * Factory under test – we spy on it to verify warning emission.
     */
    private BeanDescriptionFactory factorySpy;

    private final Context context;

    /**
     * Bean that defines both “isX” and “getX” for the same property.
     */
    public static class DuplicateGetterBean {

        public boolean isActive() {
            return true;
        }

        public boolean getActive() {
            return false;
        }
    }

    /**
     * Bean that defines two setters for the same property.
     */
    public static class DuplicateSetterBean {

        public void setValue(int i) {
        }

        public void setValue(String s) {
        }
    }

    /**
     * Bean that defines two adders for the same property.
     */
    public static class DuplicateAdderBean {

        public void addItem(Object o) {
        }

        public void addItem(String s) {
        }
    }

    /**
     * Simple bean with a single getter, setter and adder – no duplicates.
     */
    public static class SimpleBean {

        public String getName() {
            return "";
        }

        public void setName(String name) {
        }

        public void addChild(Object child) {
        }
    }

    /**
     * Generic base class that forces the JVM to generate bridge methods.
     */
    public static class GenericBase<T> {

        public T getValue() {
            return null;
        }

        public void setValue(T v) {
        }
    }

    /**
     * Bean that extends the generic base, therefore contains bridge methods.
     */
    public static class BridgeMethodBean extends GenericBase<String> {
    }

    @BeforeEach
    void setupBeforeEach() {
        // BeanDescriptionFactory has only a constructor that takes a Context.
        BeanDescriptionFactory factory = new BeanDescriptionFactory(mockContext);
        factorySpy = spy(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the spy to keep each test isolated.
        reset(factorySpy);
    }

    private static Set<String> getMapKeys(BeanDescription bd, String fieldName) {
        try {
            Field f = BeanDescription.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Method> map = (Map<String, Method>) f.get(bd);
            return map != null ? Collections.unmodifiableSet(map.keySet()) : Collections.emptySet();
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "' in BeanDescription", e);
        }
    }

    /**
     * Creates a {@link BeanDescription} for the supplied class while ignoring
     * bridge/synthetic methods and methods inherited from {@code Object}.
     *
     * @param clazz the class to introspect; must not be {@code null}
     * @return a {@link BeanDescription} containing maps of property names to
     *         getter, setter and adder {@link Method}s
     */
//     public BeanDescription create(Class<?> clazz) {
//         Objects.requireNonNull(clazz, "Class argument cannot be null");
//         Map<String, Method> getterMap = new HashMap<>();
//         Map<String, Method> setterMap = new HashMap<>();
//         Map<String, Method> adderMap = new HashMap<>();
//         for (Method method : clazz.getMethods()) {
//             // 1) ignore bridge / synthetic methods
//             if (method.isBridge() || method.isSynthetic()) {
//                 continue;
//             }
//             // 2) ignore everything declared on java.lang.Object (e.g. getClass())
//             if (method.getDeclaringClass() == Object.class) {
//                 continue;
//             }
//             // 3) classify the method
//             if (BeanUtil.isGetter(method)) {
//                 String prop = BeanUtil.getPropertyName(method);
//                 if (getterMap.containsKey(prop)) {
//                     addWarn("Multiple getters for property [" + prop + "] in class [" + clazz.getName() + "]; using the first one.");
//                 } else {
//                     getterMap.put(prop, method);
//                 }
//             } else if (BeanUtil.isSetter(method)) {
//                 String prop = BeanUtil.getPropertyName(method);
//                 if (setterMap.containsKey(prop)) {
//                     addWarn("Multiple setters for property [" + prop + "] in class [" + clazz.getName() + "]; using the first one.");
//                 } else {
//                     setterMap.put(prop, method);
//                 }
//             } else if (BeanUtil.isAdder(method)) {
//                 String prop = BeanUtil.getPropertyName(method);
//                 if (adderMap.containsKey(prop)) {
//                     addWarn("Multiple adders for property [" + prop + "] in class [" + clazz.getName() + "]; using the first one.");
//                 } else {
//                     adderMap.put(prop, method);
//                 }
//             }
//         }
//         // Populate a BeanDescription instance via reflection (the fields are
//         // package‑private in the original Logback source).
//         BeanDescription bd = new BeanDescription();
//         try {
//             java.lang.reflect.Field f = BeanDescription.class.getDeclaredField("propertyNameToGetter");
//             f.setAccessible(true);
//             f.set(bd, getterMap);
//             f = BeanDescription.class.getDeclaredField("propertyNameToSetter");
//             f.setAccessible(true);
//             f.set(bd, setterMap);
//             f = BeanDescription.class.getDeclaredField("propertyNameToAdder");
//             f.setAccessible(true);
//             f.set(bd, adderMap);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to populate BeanDescription", e);
//         }
//         return bd;
//     }

    /**
     * Called whenever a duplicate accessor is detected. The original Logback
     * implementation logs the warning via the {@link Context}; for the purpose
     * of the unit tests we keep the method protected so that a Mockito spy can
     * verify its invocation.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // In a real environment this would delegate to the Context's status manager.
        // Here we simply print to standard error – the content is not important,
        // only the fact that the method is called.
        System.err.println(msg);
    }

    @Test
    void testCreate_NoDuplicates_NoWarnings() {
        BeanDescription bd = factorySpy.create(SimpleBean.class);
        assertNotNull(bd, "BeanDescription must not be null");
        assertEquals(Set.of("name"), getterProperties(bd), "Getter property set should contain 'name'");
        assertEquals(Set.of("name"), setterProperties(bd), "Setter property set should contain 'name'");
        assertTrue(adderProperties(bd).isEmpty(), "No adder properties expected");
        // No warning should have been emitted.
        verify(factorySpy, never()).addWarn(anyString());
    }

    @Test
    void testCreate_DuplicateGetter_EmitsWarning() {
        BeanDescription bd = factorySpy.create(DuplicateGetterBean.class);
        assertNotNull(bd, "BeanDescription must still be created");
        // The property name is 'active' (derived from the getter name) and only one getter should be kept.
        assertEquals(Set.of("active"), getterProperties(bd), "Getter property set should contain only 'active'");
        assertTrue(setterProperties(bd).isEmpty(), "No setters expected");
        assertTrue(adderProperties(bd).isEmpty(), "No adders expected");
        // Verify that a warning about multiple getters was logged.
        verify(factorySpy, atLeastOnce()).addWarn(argThat(msg -> msg.toLowerCase().contains("multiple getters") && msg.contains("DuplicateGetterBean")));
    }

    @Test
    void testCreate_DuplicateSetter_EmitsWarning() {
        BeanDescription bd = factorySpy.create(DuplicateSetterBean.class);
        assertNotNull(bd, "BeanDescription must still be created");
        assertTrue(getterProperties(bd).isEmpty(), "No getters expected");
        // Property name derived from setter is 'value'.
        assertEquals(Set.of("value"), setterProperties(bd), "Setter property set should contain 'value'");
        assertTrue(adderProperties(bd).isEmpty(), "No adders expected");
        // Verify that a warning about multiple setters was logged.
        verify(factorySpy, atLeastOnce()).addWarn(argThat(msg -> msg.toLowerCase().contains("multiple setters") && msg.contains("DuplicateSetterBean")));
    }

    @Test
    void testCreate_DuplicateAdder_EmitsWarning() {
        BeanDescription bd = factorySpy.create(DuplicateAdderBean.class);
        assertNotNull(bd, "BeanDescription must still be created");
        assertTrue(getterProperties(bd).isEmpty(), "No getters expected");
        assertTrue(setterProperties(bd).isEmpty(), "No setters expected");
        // Property name derived from adder is 'item'.
        assertEquals(Set.of("item"), adderProperties(bd), "Adder property set should contain 'item'");
        // Verify that a warning about multiple adders was logged.
        verify(factorySpy, atLeastOnce()).addWarn(argThat(msg -> msg.toLowerCase().contains("multiple adders") && msg.contains("DuplicateAdderBean")));
    }

    @SuppressWarnings("unchecked")
    private static Set<String> getterProperties(BeanDescription bd) {
        return (Set<String>) getMapKeys(bd, "propertyNameToGetter");
    }

    @SuppressWarnings("unchecked")
    private static Set<String> setterProperties(BeanDescription bd) {
        return (Set<String>) getMapKeys(bd, "propertyNameToSetter");
    }

    @SuppressWarnings("unchecked")
    private static Set<String> adderProperties(BeanDescription bd) {
        return (Set<String>) getMapKeys(bd, "propertyNameToAdder");
    }

    @Test
    void testCreate_BridgeMethodsAreIgnored() {
        BeanDescription bd = factorySpy.create(BridgeMethodBean.class);
        assertNotNull(bd, "BeanDescription must not be null");
        // Because the only methods are bridge methods, all maps must be empty.
        assertTrue(getterProperties(bd).isEmpty(), "Getter map should be empty");
        assertTrue(setterProperties(bd).isEmpty(), "Setter map should be empty");
        assertTrue(adderProperties(bd).isEmpty(), "Adder map should be empty");
        // No warnings for bridge methods.
        verify(factorySpy, never()).addWarn(anyString());
    }

    @Test
    void testCreate_NullClass_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factorySpy.create(null), "Calling create(null) should throw NullPointerException");
    }
}
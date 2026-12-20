package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObj_Test {

    /**
     * Shared context for all tests – created once before any test runs.
     */
    private static Context staticContext;

    /**
     * Instance specific fields, re‑initialised before each test.
     */
    private BeanDescriptionCache beanDescriptionCache;

    private House house;

    private PropertySetter setter;

    /**
     * Simple POJO used to verify that user‑defined classes are handled correctly.
     */
    static class MyBean {

        private String value = "default";

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    /**
     * Marker interface for creating a dynamic proxy instance.
     */
    interface MarkerInterface {
        // No methods – used only for proxy creation.
    }

    /**
     * Minimal bean used by the original test to demonstrate property setting.
     */
    static class House {

        private String name;

        private int count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Logback provides a simple {@link Context} implementation.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh BeanDescriptionCache and target object
        beanDescriptionCache = new BeanDescriptionCache(staticContext);
        // the object whose properties are set
        house = new House();
        setter = new PropertySetter(beanDescriptionCache, house);
        // required for internal logging
        setter.setContext(staticContext);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up static resources if any (none needed here).
        staticContext = null;
    }

    /**
     * Provides a mix of object types to verify that {@link PropertySetter#getObj()}
     * returns the exact same instance regardless of its concrete class.
     */
    private static Stream<Arguments> diverseObjectsProvider() {
        // Integer wrapper
        Integer intObj = Integer.valueOf(42);
        // Simple String
        String strObj = "test";
        // Custom user‑defined bean
        MyBean beanObj = new MyBean();
        // Primitive array (int[])
        int[] arrayObj = new int[] { 1, 2, 3 };
        // Dynamic proxy implementing a marker interface
        MarkerInterface proxyObj = (MarkerInterface) Proxy.newProxyInstance(MarkerInterface.class.getClassLoader(), new Class<?>[] { MarkerInterface.class }, new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                // No‑op implementation – return default values
                return null;
            }
        });
        return Stream.of(Arguments.of(intObj, "Integer instance"), Arguments.of(strObj, "String instance"), Arguments.of(beanObj, "Custom bean instance"), Arguments.of(arrayObj, "int[] array instance"), Arguments.of(proxyObj, "Dynamic proxy instance"));
    }

    @Test
    void getObj_returnsTheObjectPassedToConstructor() {
        // GIVEN a regular non‑null target object
        House house = new House();
        // WHEN the PropertySetter is created
        setter = new PropertySetter(beanDescriptionCache, house);
        setter.setContext(staticContext);
        // THEN the accessor must return the exact same instance
        Object returned = setter.getObj();
        assertNotNull(returned, "getObj() must never return null for a non‑null constructor argument");
        assertSame(house, returned, "getObj() should return the exact instance supplied to the constructor");
    }

    @Test
    void getObj_isConsistentAfterSettingProperties() {
        // GIVEN a target object with mutable properties
        House house = new House();
        setter = new PropertySetter(beanDescriptionCache, house);
        setter.setContext(staticContext);
        // WHEN some properties are set via the public API
        setter.setProperty("name", "test-house");
        setter.setProperty("count", "5");
        // THEN the reference must stay unchanged and the object must be mutated
        Object afterSetting = setter.getObj();
        assertSame(house, afterSetting, "The object reference must stay unchanged after invoking other public methods");
        assertEquals("test-house", house.getName());
        assertEquals(5, house.getCount());
    }

    @Test
    void getObj_returnsNullWhenConstructedWithNull() {
        // GIVEN a null reference passed to the constructor
        setter = new PropertySetter(beanDescriptionCache, null);
        setter.setContext(staticContext);
        // WHEN the accessor is called
        Object returned = setter.getObj();
        // THEN it must return null (the constructor is allowed to accept null)
        assertNull(returned, "getObj() should return null when PropertySetter is constructed with a null reference");
    }

    @ParameterizedTest(name = "getObj() returns the same instance for {1}")
    @MethodSource("diverseObjectsProvider")
    void getObj_returnsExactInstanceForVariousObjectTypes(Object target, String description) {
        // GIVEN a PropertySetter constructed with the supplied target object
        setter = new PropertySetter(beanDescriptionCache, target);
        setter.setContext(staticContext);
        // WHEN the accessor is invoked
        Object returned = setter.getObj();
        // THEN the returned reference must be the exact same instance
        assertSame(target, returned, () -> "getObj() should return the original " + description + " that was passed to the constructor");
    }
}

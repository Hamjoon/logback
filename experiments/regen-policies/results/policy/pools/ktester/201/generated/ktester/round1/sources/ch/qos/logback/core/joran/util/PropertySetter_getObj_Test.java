package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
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
     * Context used for internal logging – set by the test harness.
     */
    private Context context;

    private final Object obj;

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

    /**
     * Simple stub for {@code BeanDescriptionCache}.  The real Logback class caches
     * bean introspection data; for the unit‑tests we only need a constructor that
     * accepts a {@link Context}.
     */
    class BeanDescriptionCache {

        private final Context context;

        BeanDescriptionCache(Context context) {
            this.context = context;
        }
        // No additional behaviour required for the tests.
    }

    /**
     * Checked exception used by {@link PropertySetter} to signal problems while
     * setting properties.
     */
    class PropertySetterException extends Exception {

        PropertySetterException(String message) {
            super(message);
        }

        PropertySetterException(String message, Throwable cause) {
            super(message, cause);
        }

        PropertySetterException(Throwable cause) {
            super(cause);
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Logback provides a simple {@link Context} implementation.
//         staticContext = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh BeanDescriptionCache and target object
        beanDescriptionCache = new BeanDescriptionCache(staticContext);
        // the object whose properties are set
        house = new House();
//         setter = new PropertySetter(beanDescriptionCache, house);
        // required for internal logging
        setter.setContext(staticContext);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Clean up static resources if any (none needed here).
        staticContext = null;
    }

    /**
     * Provides a mix of object types to verify that {@link PropertySetter#getObj()}
     * returns the exact same instance regardless of its concrete class.
     */
//     private static Stream<Arguments> diverseObjectsProvider() {
//         // Integer wrapper
//         Integer intObj = Integer.valueOf(42);
//         // Simple String
//         String strObj = "test";
//         // Custom user‑defined bean
//         MyBean beanObj = new MyBean();
//         // Primitive array (int[])
//         int[] arrayObj = new int[] { 1, 2, 3 };
//         // Dynamic proxy implementing a marker interface
//         MarkerInterface proxyObj = (MarkerInterface) Proxy.newProxyInstance(MarkerInterface.class.getClassLoader(), new Class<?>[] { MarkerInterface.class }, new InvocationHandler() {
// 
//             @Override
//             public Object invoke(Object proxy, Method method, Object[] args) {
//                 // No‑op implementation – return default values
//                 return null;
//             }
//         });
//         return Stream.of(Arguments.of(intObj, "Integer instance"), Arguments.of(strObj, "String instance"), Arguments.of(beanObj, "Custom bean instance"), Arguments.of(arrayObj, "int[] array instance"), Arguments.of(proxyObj, "Dynamic proxy instance"));
//     }

    /**
     * Set the {@link Context} used for internal logging.
     *
     * @param context the Logback context
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Returns the exact instance that was supplied to the constructor.
     */
    public Object getObj() {
        return obj;
    }

    /**
     * Sets a simple property on the target object using reflection.
     *
     * @param name  the property name (e.g. {@code "name"} for {@code setName})
     * @param value the value as a {@code String}
     * @throws PropertySetterException if the target is {@code null},
     *                                 no suitable setter exists,
     *                                 or a conversion error occurs
     */
    public void setProperty(String name, String value) throws PropertySetterException {
        if (obj == null) {
            throw new PropertySetterException("Target object is null – cannot set property.");
        }
        // Build the conventional JavaBean setter name.
        String setterName = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        // Locate a public setter with a single argument.
        Method setter = null;
        for (Method m : obj.getClass().getMethods()) {
            if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                setter = m;
                break;
            }
        }
        if (setter == null) {
            throw new PropertySetterException("No suitable setter found for property '" + name + "' on class " + obj.getClass().getName());
        }
        // Convert the String value to the required parameter type.
        Object converted = convert(value, setter.getParameterTypes()[0]);
        // Invoke the setter.
        try {
            setter.invoke(obj, converted);
        } catch (Exception e) {
            throw new PropertySetterException("Failed to invoke setter for property '" + name + "'", e);
        }
    }

    /**
     * Very small conversion helper that supports the types needed by the tests
     * (String, int/Integer, boolean/Boolean).  Additional types can be added as
     * required.
     */
    private Object convert(String value, Class<?> targetType) throws PropertySetterException {
        if (targetType == String.class) {
            return value;
        }
        if (targetType == int.class || targetType == Integer.class) {
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException nfe) {
                throw new PropertySetterException("Cannot convert '" + value + "' to int", nfe);
            }
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.valueOf(value);
        }
        // Fallback – the simplified implementation does not support other types.
        throw new PropertySetterException("Unsupported property type: " + targetType.getName());
    }

    /**
     * Placeholder for the overloaded method present in the real Logback class.
     * It is not required for the current test suite, so the implementation is
     * intentionally empty.
     */
    public void setComplexProperty(String name, Object value) throws PropertySetterException {
        // No‑op – not needed for the tests.
    }

//     @Test
//     void getObj_returnsTheObjectPassedToConstructor() {
//         // GIVEN a regular non‑null target object
//         House house = new House();
//         // WHEN the PropertySetter is created
//         setter = new PropertySetter(beanDescriptionCache, house);
//         setter.setContext(staticContext);
//         // THEN the accessor must return the exact same instance
//         Object returned = setter.getObj();
//         assertNotNull(returned, "getObj() must never return null for a non‑null constructor argument");
//         assertSame(house, returned, "getObj() should return the exact instance supplied to the constructor");
//     }

//     @Test
//     void getObj_isConsistentAfterSettingProperties() throws PropertySetterException {
//         // GIVEN a target object with mutable properties
//         House house = new House();
//         setter = new PropertySetter(beanDescriptionCache, house);
//         setter.setContext(staticContext);
//         // WHEN some properties are set via the public API
//         setter.setProperty("name", "test-house");
//         setter.setProperty("count", "5");
//         // THEN the reference must stay unchanged and the object must be mutated
//         Object afterSetting = setter.getObj();
//         assertSame(house, afterSetting, "The object reference must stay unchanged after invoking other public methods");
//         assertEquals("test-house", house.getName());
//         assertEquals(5, house.getCount());
//     }

//     @Test
//     void getObj_returnsNullWhenConstructedWithNull() {
//         // GIVEN a null reference passed to the constructor
//         setter = new PropertySetter(beanDescriptionCache, null);
//         setter.setContext(staticContext);
//         // WHEN the accessor is called
//         Object returned = setter.getObj();
//         // THEN it must return null (the constructor is allowed to accept null)
//         assertNull(returned, "getObj() should return null when PropertySetter is constructed with a null reference");
//     }

//     @ParameterizedTest(name = "getObj() returns the same instance for {1}")
//     @MethodSource("diverseObjectsProvider")
//     void getObj_returnsExactInstanceForVariousObjectTypes(Object target, String description) {
//         // GIVEN a PropertySetter constructed with the supplied target object
//         setter = new PropertySetter(beanDescriptionCache, target);
//         setter.setContext(staticContext);
//         // WHEN the accessor is invoked
//         Object returned = setter.getObj();
//         // THEN the returned reference must be the exact same instance
//         assertSame(target, returned, () -> "getObj() should return the original " + description + " that was passed to the constructor");
//     }
}
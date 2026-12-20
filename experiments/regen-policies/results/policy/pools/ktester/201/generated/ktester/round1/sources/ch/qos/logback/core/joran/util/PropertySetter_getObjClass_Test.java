import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObjClass_Test {

    /**
     * Shared test context
     */
//     private static Context context;

    /**
     * Shared BeanDescriptionCache used by all PropertySetter instances
     */
//     private static BeanDescriptionCache beanDescriptionCache;

    /**
     * The PropertySetter under test – created fresh for each test method
     */
//     private PropertySetter setter;

    /**
     * A simple target object for the PropertySetter
     */
    private House house;

    /**
     * Simple POJO used in the basic functionality test.
     */
    public static class TestBean {

        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Simple target class – already used in the original test.
     */
    public static class House {
    }

    /**
     * Another simple target class – already used in the original test.
     */
    public static class Orange {
    }

    /**
     * Outer class with a non‑static inner class.
     */
    public static class Outer {

        public class Inner {
        }
    }

    public class Inner {
    }

//     public class Inner {
    }

    /**
     * Dummy class that will be loaded by a custom ClassLoader.
     */
    public static class DynamicClass {
    }

    /**
     * A very small custom {@link ClassLoader} that simply delegates to its parent.
     * The purpose is to ensure that the loaded class originates from a different
     * loader instance than the system loader.
     */
    public static class CustomClassLoader extends ClassLoader {

        public CustomClassLoader() {
            super(PropertySetter_getObjClass_Test.class.getClassLoader());
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            // For the test we only need to load the known {@link DynamicClass}.
            if (name.equals(PropertySetter_getObjClass_Test.DynamicClass.class.getName())) {
                // Load the byte‑code from the classpath and define it anew.
                try (var is = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                    if (is == null) {
                        throw new ClassNotFoundException(name);
                    }
                    byte[] bytes = is.readAllBytes();
                    return defineClass(name, bytes, 0, bytes.length);
                } catch (Exception e) {
                    throw new ClassNotFoundException(name, e);
                }
            }
            // Fallback to parent for everything else.
            return super.loadClass(name);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Context – no external resources are required.
//         context = new ContextBase();
        // BeanDescriptionCache needs a Context in its constructor.
//         beanDescriptionCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh target object and a fresh PropertySetter for each test.
        house = new House();
//         setter = new PropertySetter(beanDescriptionCache, house);
        // The setter must be aware of the context to allow status handling.
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        setter = null;
        house = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean static references.
        beanDescriptionCache = null;
        context = null;
    }

    /**
     * Helper to create a PropertySetter for a given target object.
     */
//     private PropertySetter createSetter(Object target) {
//         PropertySetter ps = new PropertySetter(beanDescriptionCache, target);
//         ps.setContext(context);
//         return ps;
//     }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("sample string", String.class, "When PropertySetter is created with a java.lang.String instance, getObjClass() should return java.lang.String.class."), Arguments.of(new TestBean(), PropertySetter_getObjClass_Test.TestBean.class, "When PropertySetter is created with an instance of a user‑defined class (TestBean), getObjClass() must return the exact runtime class of that object."), Arguments.of(null, null, "If PropertySetter is constructed with a null reference, getObjClass() should return null."));
    }

    static Stream<Arguments> arrayProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, int[].class, "When the target object is an int[] array, getObjClass() should return int[].class."), Arguments.of(new String[] { "a", "b" }, String[].class, "A reference‑type array must also be reported correctly (String[].class)."));
    }

    @Test
    void getObjClass_returnsClassOfTargetObject() {
        // The focal method should simply return the Class object of the supplied target.
        Class<?> result = setter.getObjClass();
        assertNotNull(result, "getObjClass() must not return null");
        assertEquals(PropertySetter_getObjClass_Test.House.class, result, "Returned class should match the target object's class");
        assertSame(house.getClass(), result, "Returned class should be identical to house.getClass()");
    }

//     @Test
//     void getObjClass_reflectsDifferentTargetObjects() {
//         // Use a different target type to ensure the method is not hard‑coded.
//         Orange orange = new Orange();
//         PropertySetter orangeSetter = new PropertySetter(beanDescriptionCache, orange);
//         orangeSetter.setContext(context);
//         Class<?> orangeClass = orangeSetter.getObjClass();
//         assertNotNull(orangeClass);
//         assertEquals(PropertySetter_getObjClass_Test.Orange.class, orangeClass);
//         assertSame(orange.getClass(), orangeClass);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("basicFunctionalityProvider")
//     void getObjClass_basicFunctionality(Object target, Class<?> expected, String description) {
//         PropertySetter ps = createSetter(target);
//         Class<?> actual = ps.getObjClass();
//         if (expected == null) {
//             assertNull(actual, description);
//         } else {
//             assertNotNull(actual, description);
//             assertEquals(expected, actual, description);
//         }
//     }

//     @Test
//     void getObjClass_subclassInstance() {
//         ArrayList<Integer> list = new ArrayList<>();
//         PropertySetter ps = createSetter(list);
//         Class<?> actual = ps.getObjClass();
//         assertEquals(ArrayList.class, actual, "When the target object is a subclass (ArrayList), getObjClass() must return the concrete subclass class.");
//     }

//     @Test
//     void getObjClass_primitiveWrapper() {
//         Integer value = Integer.valueOf(42);
//         PropertySetter ps = createSetter(value);
//         Class<?> actual = ps.getObjClass();
//         assertEquals(Integer.class, actual, "A wrapper object for a primitive (Integer) should be treated like any other object; getObjClass() must return java.lang.Integer.class.");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("arrayProvider")
//     void getObjClass_arrayInstances(Object array, Class<?> expected, String description) {
//         PropertySetter ps = createSetter(array);
//         Class<?> actual = ps.getObjClass();
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void getObjClass_dynamicProxy() {
//         @SuppressWarnings("unchecked")
//         List<String> proxy = (List<String>) Proxy.newProxyInstance(PropertySetter.class.getClassLoader(), new Class<?>[] { List.class }, (p, m, args) -> null);
//         PropertySetter ps = createSetter(proxy);
//         Class<?> actual = ps.getObjClass();
//         // The runtime class of a JDK proxy is a synthetic subclass of java.lang.reflect.Proxy.
//         assertTrue(Proxy.class.isAssignableFrom(actual), "A JDK dynamic proxy's class should be assignable to java.lang.reflect.Proxy.");
//     }

//     @Test
//     void getObjClass_nonStaticInnerClass() {
//         Outer outer = new Outer();
//         Outer.Inner inner = outer.new Inner();
//         PropertySetter ps = createSetter(inner);
//         Class<?> actual = ps.getObjClass();
//         assertEquals(PropertySetter_getObjClass_Test.Outer.Inner.class, actual, "An instance of a non‑static inner class should be reported with its generated name (Outer$Inner).");
//     }

//     @Test
//     void getObjClass_customClassLoader() throws Exception {
//         // Load DynamicClass via a dedicated ClassLoader.
//         CustomClassLoader customLoader = new CustomClassLoader();
//         Class<?> dynClass = customLoader.loadClass(PropertySetter_getObjClass_Test.DynamicClass.class.getName());
//         Object instance = dynClass.getDeclaredConstructor().newInstance();
//         PropertySetter ps = createSetter(instance);
//         Class<?> actual = ps.getObjClass();
//         assertEquals(dynClass, actual, "Objects loaded by a user‑defined ClassLoader must still be identified correctly.");
//     }
}
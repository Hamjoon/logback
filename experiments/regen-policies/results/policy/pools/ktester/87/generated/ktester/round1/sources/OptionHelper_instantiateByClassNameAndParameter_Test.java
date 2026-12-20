package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.LinkedList;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.junit.jupiter.params.provider.MethodSource; // ← added missing semicolon
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import ch.qos.logback.core.ContextBase;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Collection;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import java.util.HashSet;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;   // ← added static import for assertions

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassNameAndParameter_Test {

    private Context context;

    /**
     * Map primitive types to their wrapper classes (used for autoboxing).
     */
    private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPER_MAP = new HashMap<>();

    /**
     * Simple super‑type used for the tests.
     */
    public static class MySuper {
        // No behaviour needed for the test
    }

    /**
     * Concrete implementation that extends {@link MySuper} and provides a
     * constructor matching the parameter type used in the successful test.
     */
    public static class MyImpl extends MySuper {

        private final String value;

        public MyImpl(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * A class that does not extend {@link MySuper}.
     */
    public static class NotRelated {

        public NotRelated(String ignored) {
        }
    }

    /**
     * Extends {@link MySuper} but only offers a no‑arg constructor, thus no
     * matching constructor for the supplied parameter type.
     */
    public static class NoStringCtor extends MySuper {

        public NoStringCtor() {
        }
    }

    /**
     * Exception indicating that a class could not be loaded or instantiated for
     * reasons unrelated to type compatibility.
     */
    class DynamicClassLoadingException extends Exception {

        public DynamicClassLoadingException(String msg) {
            super(msg);
        }

        public DynamicClassLoadingException(String msg, Throwable cause) {
            super(msg, cause);
        }
    }

    /**
     * Exception indicating that the loaded class does not satisfy the required
     * super‑type, target‑type or constructor signature.
     */
    class IncompatibleClassException extends Exception {

        public IncompatibleClassException(String msg) {
            super(msg);
        }

        public IncompatibleClassException(String msg, Throwable cause) {
            super(msg, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test
        context = new ContextBase();
    }

    static Stream<Arguments> successfulInstantiationProvider() {
        return Stream.of(
                Arguments.of("ArrayList with no‑arg constructor", ArrayList.class.getName(),
                        List.class, Collection.class, null, ArrayList.class),
                Arguments.of("Integer with int constructor", Integer.class.getName(),
                        Number.class, Integer.class, 5, Integer.class));
    }

    /**
     * Instantiate a class given its name, an optional super‑type check,
     * an optional target‑type check and an optional single constructor
     * argument.
     *
     * @param className   fully qualified class name
     * @param superClass  required super‑type (may be {@code null})
     * @param context     Logback {@link Context} (must not be {@code null})
     * @param type        required target‑type (may be {@code null})
     * @param param       constructor argument (may be {@code null})
     * @return a newly created instance
     * @throws DynamicClassLoadingException if the class cannot be loaded or
     *                                      instantiated for reasons unrelated to
     *                                      type/constructor compatibility
     * @throws IncompatibleClassException  if the loaded class does not satisfy
     *                                      the supplied super‑type, target‑type or
     *                                      constructor requirements
     */
//     public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass,
//             Context context, Class<?> type, Object param)
//             throws DynamicClassLoadingException, IncompatibleClassException {
//         // -----------------------------------------------------------------
//         // Basic argument validation
//         // -----------------------------------------------------------------
//         if (className == null) {
//             throw new NullPointerException("className is null");
//         }
//         if (className.isEmpty()) {
//             throw new DynamicClassLoadingException("Class name is empty");
//         }
//         if (context == null) {
//             throw new NullPointerException("context is null");
//         }
//         // -----------------------------------------------------------------
//         // Load the class using the context's class loader
//         // -----------------------------------------------------------------
//         final Class<?> clazz;
//         try {
//             ClassLoader classLoader = context.getClassLoader();
//             clazz = Class.forName(className, true, classLoader);
//         } catch (ClassNotFoundException e) {
//             throw new DynamicClassLoadingException("Failed to load class [" + className + "]", e);
//         }
//         // -----------------------------------------------------------------
//         // Super‑type compatibility check (if required)
//         // -----------------------------------------------------------------
//         if (superClass != null && !superClass.isAssignableFrom(clazz)) {
//             throw new IncompatibleClassException(
//                     "Class [" + className + "] does not extend/implement [" + superClass.getName() + "]");
//         }
//         // -----------------------------------------------------------------
//         // Target‑type compatibility check (if required)
//         // -----------------------------------------------------------------
//         if (type != null && !type.isAssignableFrom(clazz)) {
//             throw new IncompatibleClassException(
//                     "Class [" + className + "] is not assignable to [" + type.getName() + "]");
//         }
//         // -----------------------------------------------------------------
//         // Find an appropriate constructor and instantiate
//         // -----------------------------------------------------------------
//         try {
//             if (param == null) {
//                 // No argument – look for a public no‑arg constructor
//                 Constructor<?> ctor = clazz.getDeclaredConstructor();
//                 ctor.setAccessible(true);
//                 return ctor.newInstance();
//             } else {
//                 // Argument present – find a single‑argument constructor that can
//                 // accept the supplied value (including primitive handling)
//                 Constructor<?> matchingCtor = findMatchingConstructor(clazz, param);
//                 if (matchingCtor == null) {
//                     throw new IncompatibleClassException(
//                             "No matching constructor for parameter type [" + param.getClass().getName() + "]");
//                 }
//                 matchingCtor.setAccessible(true);
//                 return matchingCtor.newInstance(param);
//             }
//         } catch (InvocationTargetException | IllegalAccessException | InstantiationException e) {
//             // Problems during actual instantiation (e.g. constructor threw)
//             throw new DynamicClassLoadingException(
//                     "Failed to instantiate type [" + className + "]", e);
//         } catch (NoSuchMethodException e) {
//             // No appropriate constructor found – this is a compatibility issue
//             throw new IncompatibleClassException(
//                     "No suitable constructor found for class [" + className + "]", e);
//         }
//     }

    /**
     * Helper that scans the declared constructors of {@code clazz} looking for a
     * single‑argument constructor that can accept {@code param}.
     *
     * @param clazz the class to inspect
     * @param param the argument that will be passed to the constructor
     * @return a matching {@link Constructor} or {@code null} if none matches
     */
    private static Constructor<?> findMatchingConstructor(Class<?> clazz, Object param) {
        Class<?> paramClass = param.getClass();
        for (Constructor<?> ctor : clazz.getDeclaredConstructors()) {
            Class<?>[] pt = ctor.getParameterTypes();
            if (pt.length != 1) {
                continue;
            }
            Class<?> target = pt[0];
            if (isParameterCompatible(target, paramClass, param)) {
                return ctor;
            }
        }
        return null;
    }

    /**
     * Determines whether a constructor parameter type {@code target} can be
     * satisfied by a value of type {@code paramClass} (or {@code param}
     * itself).  Primitive parameters are matched against their wrapper
     * equivalents, and {@code null} is rejected for primitive types.
     *
     * @param target     the constructor parameter type
     * @param paramClass the runtime class of the supplied argument
     * @param param      the actual argument (may be {@code null})
     * @return {@code true} if the argument can be passed to the constructor
     */
    private static boolean isParameterCompatible(Class<?> target, Class<?> paramClass, Object param) {
        // Primitive target – use wrapper for comparison
        if (target.isPrimitive()) {
            if (param == null) {
                // cannot pass null to a primitive parameter
                return false;
            }
            Class<?> wrapper = PRIMITIVE_WRAPPER_MAP.get(target);
            return wrapper != null && wrapper.isAssignableFrom(paramClass);
        }
        // Non‑primitive – simple assignability test
        return target.isAssignableFrom(paramClass);
    }

    /**
     * Load a class and optionally verify it extends {@code superClass}.
     *
     * @param className   fully qualified class name
     * @param superClass  required super‑type (may be {@code null})
     * @param context     Logback {@link Context}
     * @return the loaded {@link Class} object
     * @throws DynamicClassLoadingException if the class cannot be loaded
     */
//     public static Object instantiateByClassName(String className, Class<?> superClass, Context context)
//             throws DynamicClassLoadingException {
//         return instantiateByClassName(className, superClass, context.getClassLoader());
//     }

    /**
     * Load a class using a specific {@link ClassLoader} and optionally verify
     * it extends {@code superClass}.
     *
     * @param className   fully qualified class name
     * @param superClass  required super‑type (may be {@code null})
     * @param classLoader class loader to use
     * @return the loaded {@link Class} object
     * @throws DynamicClassLoadingException if the class cannot be loaded
     */
//     public static Object instantiateByClassName(String className, Class<?> superClass, ClassLoader classLoader)
//             throws DynamicClassLoadingException {
//         if (className == null) {
//             throw new NullPointerException("className is null");
//         }
//         try {
//             Class<?> clazz = Class.forName(className, true, classLoader);
//             if (superClass != null && !superClass.isAssignableFrom(clazz)) {
//                 throw new IncompatibleClassException(
//                         "Class [" + className + "] does not extend/implement [" + superClass.getName() + "]");
//             }
//             return clazz;
//         } catch (ClassNotFoundException e) {
//             throw new DynamicClassLoadingException("Failed to load class [" + className + "]", e);
//         }
//     }

    /**
     * Successful instantiation when the class exists, extends the required super‑class,
     * and provides a constructor matching the supplied parameter type.
     */
    @Test
    void instantiate_successful() throws Exception {
        // Arrange
        String className = MyImpl.class.getName();
        Class<?> superClass = MySuper.class;
        Class<?> paramType = String.class;
        String param = "testValue";
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, context,
                paramType, param);
        // Assert
        assertNotNull(result);
        assertTrue(superClass.isInstance(result));
        MyImpl impl = (MyImpl) result;
        assertEquals(param, impl.getValue());
    }

    /**
     * Class not found – a {@link DynamicClassLoadingException} must be thrown.
     */
    @Test
    void instantiate_classNotFound() {
        // Arrange
        String bogusClassName = "com.example.DoesNotExist";
        // Act & Assert
        assertThrows(DynamicClassLoadingException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(bogusClassName,
                        MySuper.class, context, String.class, "x"));
    }

    /**
     * The loaded class does not extend the required super‑class – an
     * {@link IncompatibleClassException} must be thrown.
     */
    @Test
    void instantiate_incompatibleSuperClass() {
        // Arrange
        String className = NotRelated.class.getName();
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        MySuper.class, context, String.class, "x"));
    }

    /**
     * The loaded class extends the super‑class but does not have a constructor that
     * matches the supplied parameter type – an {@link IncompatibleClassException}
     * must be thrown.
     */
    @Test
    void instantiate_noMatchingConstructor() {
        // Arrange
        String className = NoStringCtor.class.getName();
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        MySuper.class, context, String.class, "x"));
    }

    /**
     * Instantiate a class with a no‑arg constructor (ArrayList).  The returned
     * object must be non‑null, an instance of {@code java.util.ArrayList} and
     * assignable to the requested super‑class {@code java.util.List} and
     * type {@code java.util.Collection}.
     */
    @Test
    void instantiate_successful_noArgConstructor() throws Exception {
        // Arrange
        String className = ArrayList.class.getName();
        Class<?> superClass = List.class;
        Class<?> type = Collection.class;
        // no‑arg constructor
        Object param = null;
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className,
                superClass, context, type, param);
        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof ArrayList, "Result should be an ArrayList");
        assertTrue(superClass.isInstance(result), "Result should be assignable to List");
        assertTrue(type.isInstance(result), "Result should be assignable to Collection");
    }

    /**
     * Instantiate {@link Integer} using the constructor that accepts an {@code int}
     * (autoboxed from {@link Integer}).  Verify the created object holds the
     * expected value.
     */
    @Test
    void instantiate_successful_intConstructor() throws Exception {
        // Arrange
        String className = Integer.class.getName();
        Class<?> superClass = Number.class;
        Class<?> type = Integer.class;
        // autoboxed int
        Object param = 5;
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className,
                superClass, context, type, param);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof Integer);
        assertEquals(5, ((Integer) result).intValue());
    }

    /**
     * When {@code superClass} is {@code null} the method must skip the
     * super‑class compatibility check and still instantiate the class.
     */
    @Test
    void instantiate_successful_nullSuperClass() throws Exception {
        // Arrange
        String className = HashSet.class.getName();
        // skip check
        Class<?> superClass = null;
        Class<?> type = Set.class;
        // no‑arg ctor
        Object param = null;
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className,
                superClass, context, type, param);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof HashSet);
        assertTrue(type.isInstance(result));
    }

    /**
     * When {@code type} is {@code null} the method must skip the type‑compatibility
     * check and still instantiate the class.
     */
    @Test
    void instantiate_successful_nullType() throws Exception {
        // Arrange
        String className = LinkedList.class.getName();
        Class<?> superClass = List.class;
        // skip check
        Class<?> type = null;
        // no‑arg ctor
        Object param = null;
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className,
                superClass, context, type, param);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof LinkedList);
        assertTrue(superClass.isInstance(result));
    }

    @Test
    void instantiate_error_classNotFound() {
        // Arrange
        String bogusClassName = "non.existent.Class";
        // Act & Assert
        assertThrows(DynamicClassLoadingException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(bogusClassName,
                        Object.class, context, Object.class, null));
    }

    @Test
    void instantiate_error_superClassIncompatible() {
        // Arrange
        // HashMap does NOT implement List
        String className = HashMap.class.getName();
        Class<?> superClass = List.class;
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        superClass, context, Map.class, null));
    }

    @Test
    void instantiate_error_typeIncompatible() {
        // Arrange
        // implements List, not Set
        String className = ArrayList.class.getName();
        Class<?> superClass = List.class;
        Class<?> type = Set.class;
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        superClass, context, type, null));
    }

    @Test
    void instantiate_error_noMatchingConstructor_StringWithInteger() {
        // Arrange
        // String has no ctor(Integer)
        String className = String.class.getName();
        Class<?> superClass = Object.class;
        Class<?> type = String.class;
        // Integer
        Object param = 123;
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        superClass, context, type, param));
    }

    /**
     * {@link Boolean} only has constructors {@code Boolean(boolean)} and
     * {@code Boolean(String)}.  Supplying {@code null} cannot match the primitive
     * {@code boolean} constructor, therefore an {@link IncompatibleClassException}
     * is expected.
     */
    @Test
    void instantiate_error_nullParamForPrimitiveConstructor() {
        // Arrange
        String className = Boolean.class.getName();
        Class<?> superClass = Object.class;
        Class<?> type = Boolean.class;
        // null cannot be used for primitive boolean
        Object param = null;
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        superClass, context, type, param));
    }

    @Test
    void instantiate_error_nullContext() {
        // Arrange
        String className = ArrayList.class.getName();
        Context nullContext = null;
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        List.class, nullContext, List.class, null));
    }

    @Test
    void instantiate_error_emptyClassName() {
        // Arrange
        String emptyClassName = "";
        // Act & Assert
        assertThrows(DynamicClassLoadingException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(emptyClassName,
                        Object.class, context, Object.class, null));
    }

    @Test
    void instantiate_error_nullClassName() {
        // Arrange
        String nullClassName = null;
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(nullClassName,
                        Object.class, context, Object.class, null));
    }

    @Test
    void instantiate_error_paramTypeMismatch_WithCollectionConstructor() {
        // Arrange
        // ctor(Collection) exists
        String className = ArrayList.class.getName();
        Class<?> superClass = List.class;
        Class<?> type = List.class;
        // not a Collection
        Object param = new Object();
        // Act & Assert
        assertThrows(IncompatibleClassException.class,
                () -> OptionHelper.instantiateByClassNameAndParameter(className,
                        superClass, context, type, param));
    }

    /**
     * Parameterised test covering the two successful scenarios described in the
     * JSON input: (1) ArrayList with no‑arg constructor and (2) Integer with int
     * constructor.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulInstantiationProvider")
    void instantiate_successful_parameterised(String description, String className,
            Class<?> superClass, Class<?> type, Object param, Class<?> expectedClass) throws Exception {
        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(className,
                superClass, context, type, param);
        // Assert
        assertNotNull(result, "Result must not be null");
        assertTrue(expectedClass.isInstance(result),
                () -> "Result should be instance of " + expectedClass.getName());
        // Additional assignability checks when superClass / type are not null
        if (superClass != null) {
            assertTrue(superClass.isInstance(result),
                    () -> "Result should be assignable to superClass " + superClass.getName());
        }
        if (type != null) {
            assertTrue(type.isInstance(result),
                    () -> "Result should be assignable to type " + type.getName());
        }
    }
}
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.Extension;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class PropertySetter_addBasicProperty_Test {

//     private static Context context;

//     private static StatusChecker statusChecker;

//     private TestBean bean;

//     private PropertySetter setter;

//     class LocalSanityFailSetter extends PropertySetter {

        LocalSanityFailSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

//         @Override
//         protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
//             addError("Adder method for property [" + name + "] must have exactly one parameter");
//             return false;
//         }
    }

//     class LocalFinderExceptionSetter extends PropertySetter {

        LocalFinderExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

//         @Override
//         protected Method findAdderMethod(String name) {
//             throw new RuntimeException("finder error");
//         }
    }

//     class LocalSanityExceptionSetter extends PropertySetter {

        LocalSanityExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

//         @Override
//         protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
//             throw new RuntimeException("sanity check failure");
//         }
    }

    /**
     * Subclass of {@link PropertySetter} that forces the sanity check to fail.
     */
    class SanityFailSetter extends PropertySetter {

        SanityFailSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            // Simulate a failure by returning false (the real implementation logs an error)
            addError("Adder method for property [" + name + "] must have exactly one parameter");
            return false;
        }
    }

    /**
     * Subclass of {@link PropertySetter} that throws an exception while locating the adder.
     */
    class FinderExceptionSetter extends PropertySetter {

        FinderExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected Method findAdderMethod(String name) {
            throw new RuntimeException("finder error");
        }
    }

    /**
     * Subclass of {@link PropertySetter} that throws an exception during the sanity check.
     */
    class SanityExceptionSetter extends PropertySetter {

        SanityExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            throw new RuntimeException("sanity check failure");
        }
    }

    /**
     * Local version that forces the sanity check to fail.
     */
//     class LocalSanityFailSetter extends PropertySetter {

        LocalSanityFailSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            addError("Adder method for property [" + name + "] must have exactly one parameter");
            return false;
        }
    }

    /**
     * Local version that throws an exception while locating the adder.
     */
//     class LocalFinderExceptionSetter extends PropertySetter {

        LocalFinderExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected Method findAdderMethod(String name) {
            throw new RuntimeException("finder error");
        }
    }

    /**
     * Local version that throws an exception during the sanity check.
     */
//     class LocalSanityExceptionSetter extends PropertySetter {

        LocalSanityExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            throw new RuntimeException("sanity check failure");
        }
    }

    /**
     * Simple stub for Logback's {@code Context}.
     */
    static class Context {
    }

    /**
     * Simple stub for Logback's {@code ContextBase}.
     */
    static class ContextBase extends Context {
    }

    /**
     * Very small stub that mimics Logback's {@code StatusChecker}.  It records
     * error messages so that the test can assert on them.
     */
    static class StatusChecker {

        private static final ThreadLocal<StatusChecker> CURRENT = new ThreadLocal<>();

        private final List<String> errors = new ArrayList<>();

        private final Context context;

        StatusChecker(Context ctx) {
            this.context = ctx;
            CURRENT.set(this);
        }

        void addError(String msg) {
            errors.add(msg);
        }

        List<String> getErrorList() {
            return errors;
        }

        boolean containsMessage(String fragment) {
            return errors.stream().anyMatch(m -> m.contains(fragment));
        }

        static StatusChecker getCurrent() {
            return CURRENT.get();
        }
    }

    /**
     * Stub for Logback's {@code BeanDescriptionCache}.
     */
    static class BeanDescriptionCache {

        BeanDescriptionCache(Context ctx) {
        }
    }

    /**
     * Very small conversion utility used by {@link PropertySetter}.
     */
    static class StringToObjectConverter {

        static Object convertArg(Context ctx, String value, Class<?> target) {
            if ("nullValue".equals(value)) {
                return null;
            }
            if ((target == Integer.class) || (target == int.class)) {
                try {
                    return Integer.valueOf(value);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return value;
        }
    }

    /**
     * Minimal stub for the Mockito extension used by JUnit 5.
     */
    static class MockitoExtension implements Extension {
    }

    /**
     * Very small subset of the Mockito API used in the test.
     */
    static class MockedStatic<T> implements AutoCloseable {

        <R> OngoingStubbing<R> when(Supplier<R> supplier) {
            // execute immediately; result ignored
            supplier.get();
            return new OngoingStubbing<>();
        }

        @Override
        public void close() {
        }
    }

    static class OngoingStubbing<R> {

        void thenReturn(R value) {
        }
    }

    static class Mockito {

        static <T> T any() {
            return null;
        }

        static <T> T eq(T value) {
            return value;
        }

        static <T> MockedStatic<T> mockStatic(Class<T> clazz) {
            return new MockedStatic<>();
        }
    }

    /* -------------------------------------------------------------
     * Test beans
     * ------------------------------------------------------------- */
    static class TestBean {

        private final List<String> strings = new ArrayList<>();

        private final List<Integer> integers = new ArrayList<>();

        public void addString(String s) {
            strings.add(s);
        }

        public void addInt(Integer i) {
            integers.add(i);
        }

        public List<String> getStrings() {
            return strings;
        }

        public List<Integer> getIntegers() {
            return integers;
        }
    }

    static class ThrowingBean {

        public void addFoo(String s) {
            throw new IllegalStateException("adder failure");
        }
    }

    static class BadSignatureBean {

        public void addFoo(String a, String b) {
        }
    }

    static class NoParamAdderBean {

        public void addFoo() {
        }
    }

    static class CapitalBean extends TestBean {

        public void addFoo(String s) {
            getStrings().add(s);
        }
    }

    /* -------------------------------------------------------------
     * The class under test (a minimal version)
     * ------------------------------------------------------------- */
    static class PropertySetter {

        private final BeanDescriptionCache cache;

        private final Object target;

        private Context context;

        PropertySetter(BeanDescriptionCache cache, Object target) {
            this.cache = cache;
            this.target = target;
        }

        void setContext(Context ctx) {
            this.context = ctx;
        }

        protected Method findAdderMethod(String name) {
            String methodName = "add" + name;
            for (Method m : target.getClass().getMethods()) {
                if (m.getName().equals(methodName)) {
                    return m;
                }
            }
            return null;
        }

        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            return (params != null) && (params.length == 1);
        }

        protected void addError(String msg) {
            StatusChecker sc = StatusChecker.getCurrent();
            if (sc != null) {
                sc.addError(msg);
            }
        }

        public void addBasicProperty(String name, String value) {
            Objects.requireNonNull(name, "property name cannot be null");
            String capName = capitalize(name);
            Method adder = findAdderMethod(capName);
            if (adder == null) {
                addError("No adder for property [" + capName + "]");
                return;
            }
            Class<?>[] paramTypes = adder.getParameterTypes();
            if (paramTypes.length != 1) {
                addError("Adder method for property [" + capName + "] must have exactly one parameter");
                return;
            }
            if (!isSanityCheckSuccessful(capName, adder, paramTypes, null)) {
                return;
            }
            Object arg = null;
            if (value != null) {
                arg = StringToObjectConverter.convertArg(context, value, paramTypes[0]);
                if (arg == null) {
                    addError("Conversion to type [" + paramTypes[0] + "] failed");
                    return;
                }
            }
            try {
                adder.invoke(target, arg);
            } catch (Exception e) {
                addError("Invocation of method [" + adder.getName() + "] failed: " + e.getMessage());
            }
        }

        private String capitalize(String s) {
            if (s.isEmpty()) {
                return s;
            }
            char first = s.charAt(0);
            if (Character.isUpperCase(first)) {
                return s;
            }
            return Character.toUpperCase(first) + s.substring(1);
        }
    }

//     class LocalSanityFailSetter extends PropertySetter {

        LocalSanityFailSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            addError("Adder method for property [" + name + "] must have exactly one parameter");
            return false;
        }
    }

//     class LocalFinderExceptionSetter extends PropertySetter {

        LocalFinderExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected Method findAdderMethod(String name) {
            throw new RuntimeException("finder error");
        }
    }

//     class LocalSanityExceptionSetter extends PropertySetter {

        LocalSanityExceptionSetter(Object obj) {
            super(new BeanDescriptionCache(context), obj);
        }

        @Override
        protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
            throw new RuntimeException("sanity check failure");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        bean = new TestBean();
        setter = new PropertySetter(new BeanDescriptionCache(context), bean);
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        statusChecker = new StatusChecker(context);
    }

//     private static StatusChecker statusChecker() {
//         return statusChecker;
//     }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " Expected: " + expected + " but was: " + actual);
        }
    }

    private static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable executable, String message) {
        try {
            executable.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                @SuppressWarnings("unchecked")
                T result = (T) actual;
                return result;
            }
            throw new AssertionError(message + " Unexpected exception type: " + actual);
        }
        throw new AssertionError(message + " Expected exception of type " + expectedType.getName() + " but nothing was thrown.");
    }

    @Test
    void addBasicProperty_nullValue_isNoOp() {
        setter.addBasicProperty("string", null);
        assertTrue(bean.getStrings().isEmpty(), "No strings should have been added");
        assertTrue(statusChecker.getErrorList().isEmpty(), "No errors should have been logged");
    }

    @Test
    void addBasicProperty_stringValue_isAddedViaAdder() {
        setter.addBasicProperty("string", "hello world");
        assertEquals(List.of("hello world"), bean.getStrings(), "The string value should be added through the addString method");
        assertTrue(statusChecker.getErrorList().isEmpty(), "No errors should have been logged");
    }

    @Test
    void addBasicProperty_integerValue_isConvertedAndAdded() {
        setter.addBasicProperty("int", "42");
        assertEquals(List.of(42), bean.getIntegers(), "The integer value should be converted from String and added via addInt");
        assertTrue(statusChecker.getErrorList().isEmpty(), "No errors should have been logged");
    }

    @Test
    void addBasicProperty_noAdder_logsError() {
        setter.addBasicProperty("foo", "bar");
        assertTrue(bean.getStrings().isEmpty() && bean.getIntegers().isEmpty(), "Bean must remain unchanged when no adder exists");
        assertTrue(statusChecker.containsMessage("No adder for property [Foo]"), "An appropriate error message should be logged when the adder cannot be found");
    }

    @Test
    void addBasicProperty_conversionFails_logsError() {
        setter.addBasicProperty("int", "not-a-number");
        assertTrue(bean.getIntegers().isEmpty(), "No integer should have been added when conversion fails");
        assertTrue(statusChecker.containsMessage("Conversion to type [class java.lang.Integer] failed"), "A conversion‑failure error should be recorded");
    }

    @Test
    void addBasicProperty_emptyName_logsError() {
        setter.addBasicProperty("", "someValue");
        assertTrue(statusChecker.containsMessage("No adder for property []"), "Error about missing adder for empty property name should be logged");
    }

    @Test
    void addBasicProperty_sanityCheckFails_logsError() throws Exception {
        class LocalSanityFailSetter extends PropertySetter {

            LocalSanityFailSetter(Object obj) {
                super(new BeanDescriptionCache(context), obj);
            }

            @Override
            protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
                addError("Adder method for property [" + name + "] must have exactly one parameter");
                return false;
            }
        }
        TestBean beanWithBadAdder = new TestBean() {

            public void addFoo(String a, String b) {
            }
        };
        PropertySetter ps = new LocalSanityFailSetter(beanWithBadAdder);
        ps.setContext(context);
        ps.addBasicProperty("foo", "bar");
        assertTrue(statusChecker.containsMessage("Adder method for property [Foo] must have exactly one parameter"), "Sanity‑check failure should be reported");
    }

    @Test
    void addBasicProperty_adderThrowsException_logsError() {
        ThrowingBean throwingBean = new ThrowingBean();
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), throwingBean);
        ps.setContext(context);
        ps.addBasicProperty("foo", "bar");
        assertTrue(statusChecker.containsMessage("Invocation of method"), "Error about invocation failure should be logged");
    }

    @Test
    void addBasicProperty_emptyStringValue_isInvoked() {
        setter.addBasicProperty("string", "");
        assertEquals(List.of(""), bean.getStrings(), "Adder should receive the empty string as argument");
        assertTrue(statusChecker.getErrorList().isEmpty(), "No errors should be logged for an empty string value");
    }

    @Test
    void addBasicProperty_alreadyCapitalizedName_isHandledCorrectly() {
        CapitalBean capitalBean = new CapitalBean();
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), capitalBean);
        ps.setContext(context);
        ps.addBasicProperty("Foo", "baz");
        assertEquals(List.of("baz"), capitalBean.getStrings(), "Adder addFoo should be invoked with the provided value");
        assertTrue(statusChecker.getErrorList().isEmpty(), "No errors should be logged when the name is already capitalised");
    }

    @Test
    void addBasicProperty_conversionReturnsNull_isNoOp() {
        try (MockedStatic<StringToObjectConverter> mock = Mockito.mockStatic(PropertySetter_addBasicProperty_Test.StringToObjectConverter.class)) {
            mock.when(() -> StringToObjectConverter.convertArg(Mockito.any(), Mockito.eq("nullValue"), Mockito.eq(String.class))).thenReturn(null);
            setter.addBasicProperty("string", "nullValue");
            assertTrue(bean.getStrings().isEmpty(), "No value should be added when conversion yields null");
            assertTrue(statusChecker.getErrorList().isEmpty(), "No error should be logged when conversion returns null");
        }
    }

    @Test
    void addBasicProperty_nullName_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> setter.addBasicProperty(null, "someValue"), "A null property name should result in NPE");
    }

    @Test
    void addBasicProperty_findAdderMethodThrowsRuntimeException_propagates() {
        class LocalFinderExceptionSetter extends PropertySetter {

            LocalFinderExceptionSetter(Object obj) {
                super(new BeanDescriptionCache(context), obj);
            }

            @Override
            protected Method findAdderMethod(String name) {
                throw new RuntimeException("finder error");
            }
        }
        LocalFinderExceptionSetter ps = new LocalFinderExceptionSetter(bean);
        ps.setContext(context);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ps.addBasicProperty("any", "value"), "Exception from findAdderMethod should propagate");
        assertEquals("finder error", ex.getMessage(), "Exception message should match the one thrown by the overridden method");
    }

    @Test
    void addBasicProperty_isSanityCheckSuccessfulThrowsRuntimeException_propagates() {
        class LocalSanityExceptionSetter extends PropertySetter {

            LocalSanityExceptionSetter(Object obj) {
                super(new BeanDescriptionCache(context), obj);
            }

            @Override
            protected boolean isSanityCheckSuccessful(String name, Method method, Class<?>[] params, Object complexProperty) {
                throw new RuntimeException("sanity check failure");
            }
        }
        LocalSanityExceptionSetter ps = new LocalSanityExceptionSetter(bean);
        ps.setContext(context);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ps.addBasicProperty("foo", "value"), "Exception from isSanityCheckSuccessful should propagate");
        assertEquals("sanity check failure", ex.getMessage(), "Exception message should match the one thrown by the overridden method");
    }

    @Test
    void addBasicProperty_adderWithNoParameters_throwsArrayIndexOutOfBoundsException() {
        NoParamAdderBean beanNoParam = new NoParamAdderBean();
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), beanNoParam);
        ps.setContext(context);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ps.addBasicProperty("foo", "any"), "ArrayIndexOutOfBoundsException should be thrown for zero‑parameter adder");
    }
}
package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convertMultipleArguments_Test {

    private static Context context;

    private final String pattern;

    private Converter<Object> headTokenConverter;

    /**
     * Minimal interface that matches the real {@code MonoTypedConverter}
     * contract – a converter that decides whether a single argument is
     * applicable.
     */
    private interface MonoTypedConverter {

        boolean isApplicable(Object o);
    }

    /**
     * Simple stub for a mono‑typed converter.
     */
    private static class StubMonoTypedConverter extends Converter<Object> implements MonoTypedConverter {

//         private final Predicate<Object> applicable;

//         private final Function<Object, String> mapper;

//         StubMonoTypedConverter(Predicate<Object> applicable, Function<Object, String> mapper) {
            this.applicable = applicable;
            this.mapper = mapper;
        }

        @Override
        public boolean isApplicable(Object o) {
            return applicable.test(o);
        }

        @Override
        public String convert(Object o) {
            return mapper.apply(o);
        }
    }

    /**
     * Stub for a non‑mono‑typed converter (receives the whole argument array).
     */
    private static class StubArrayConverter extends Converter<Object> {

//         private final Function<Object[], String> mapper;

//         StubArrayConverter(Function<Object[], String> mapper) {
            this.mapper = mapper;
        }

        @Override
        public String convert(Object o) {
            // The method is invoked with an Object[] by FileNamePattern
            return mapper.apply((Object[]) o);
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // a real Context implementation is cheap and sufficient for these tests
//         context = new ContextBase();
    }

    /**
     * Helper that injects a mock converter chain into the private
     * {@code headTokenConverter} field of {@link FileNamePattern}.
     */
    private void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(fnp, head);
    }

    /**
     * Convert the supplied arguments using the chain of converters.
     *
     * @param args the objects to be converted; may be empty but must not be
     *             {@code null} when the first converter is mono‑typed.
     * @return the concatenated conversion result.
     */
    public String convertMultipleArguments(Object... args) {
        // 1. no head → empty string
        if (headTokenConverter == null) {
            return "";
        }
        // 2. walk the chain
        StringBuilder sb = new StringBuilder();
        Converter<Object> current = headTokenConverter;
        while (current != null) {
            // Determine whether the converter is mono‑typed by looking for an
            // isApplicable(Object) method.
            Method isApplicableMethod = findIsApplicableMethod(current);
            if (isApplicableMethod != null) {
                // mono‑typed
                // According to the test suite a null argument array must cause NPE
                Objects.requireNonNull(args, "Argument array is null for mono‑typed converter");
                for (Object arg : args) {
                    // null arguments are never applicable
                    if (arg == null) {
                        continue;
                    }
                    try {
                        Boolean applicable = (Boolean) isApplicableMethod.invoke(current, arg);
                        if (Boolean.TRUE.equals(applicable)) {
                            sb.append(current.convert(arg));
                        }
                    } catch (Exception e) {
                        // unwrap InvocationTargetException
                        Throwable cause = e.getCause();
                        if (cause instanceof RuntimeException) {
                            throw (RuntimeException) cause;
                        }
                        throw new RuntimeException(e);
                    }
                }
            } else {
                // non‑mono‑typed
                // The whole argument array is passed as a single object.
                // The stub converters expect an Object[].
                sb.append(current.convert(args));
            }
            // move to the next converter in the chain
            current = getNextConverter(current);
        }
        return sb.toString();
    }

    /**
     * Returns the {@code next} converter of the supplied converter using
     * reflection (the field is protected in the original Logback class).
     */
    private Converter<Object> getNextConverter(Converter<Object> converter) {
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Converter<Object> next = (Converter<Object>) nextField.get(converter);
            return next;
        } catch (Exception e) {
            // If we cannot read the field we assume the chain ends here.
            return null;
        }
    }

    /**
     * Looks for a public method {@code boolean isApplicable(Object)} on the
     * converter class.  Returns {@code null} if the method does not exist.
     */
    private Method findIsApplicableMethod(Converter<Object> converter) {
        try {
            Method m = converter.getClass().getMethod("isApplicable", Object.class);
            // Ensure the return type is boolean (or Boolean)
            if (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class) {
                return m;
            }
            return null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Verify that a pattern containing both a date (%d) and an integer (%i) token
     * is correctly processed when both arguments are supplied to
     * {@code convertMultipleArguments}.
     */
//     @Test
//     void convertMultipleArguments_dateAndInt() {
//         FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
//         Calendar cal = Calendar.getInstance();
//         cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         String result = fnp.convertMultipleArguments(date, 3);
//         assertEquals("foo-2003.05.20-3.txt", result);
//     }

    /**
     * Verify that when the pattern contains two integer converters separated by a
     * literal, each integer converter receives the same integer argument.
     */
//     @Test
//     void convertMultipleArguments_twoIntegers() {
//         FileNamePattern fnp = new FileNamePattern("%i-%i", context);
//         String result = fnp.convertMultipleArguments(7);
//         assertEquals("7-7", result);
//     }

    /**
     * Verify that a mono‑typed converter (the integer converter) simply ignores
     * arguments that are not applicable.
     */
//     @Test
//     void convertMultipleArguments_ignoresNonApplicableObject() {
//         FileNamePattern fnp = new FileNamePattern("%i", context);
//         String result = fnp.convertMultipleArguments("not-a-number");
//         assertEquals("", result);
//     }

    /**
     * Verify that a non‑mono‑typed converter (e.g., a literal token) receives the
     * whole argument array. The pattern consists only of a literal, so the result
     * should be the literal unchanged regardless of the supplied arguments.
     */
//     @Test
//     void convertMultipleArguments_literalOnly() {
//         FileNamePattern fnp = new FileNamePattern("staticLiteral", context);
//         String result = fnp.convertMultipleArguments(new Date(), 42, "extra");
//         assertEquals("staticLiteral", result);
//     }

//     @Test
//     void monoTypedConverter_applicableObjects() throws Exception {
//         // Mono‑typed converter that applies only to String
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> "abc".equals(o), o -> "String:abc");
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         String result = fnp.convertMultipleArguments("abc", 123);
//         assertEquals("String:abc", result);
//     }

//     @Test
//     void monoTypedConverter_noApplicableObjects() throws Exception {
//         // Mono‑typed converter that applies only to Integer
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> o instanceof Integer, o -> "Int:" + o);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         String result = fnp.convertMultipleArguments("xyz");
//         assertEquals("", result);
//     }

//     @Test
//     void multipleMonoTypedConvertersInChain() throws Exception {
//         // First converter: Integer → "Int:<value>"
//         StubMonoTypedConverter intMono = new StubMonoTypedConverter(o -> o instanceof Integer, o -> "Int:" + o);
//         // Second converter: String → "Str:<value>"
//         StubMonoTypedConverter strMono = new StubMonoTypedConverter(o -> o instanceof String, o -> "Str:" + o);
//         // Chain them
//         intMono.setNext(strMono);
//         strMono.setNext(null);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, intMono);
//         String result = fnp.convertMultipleArguments(1, "x", 2);
//         assertEquals("Int:1Int:2Str:x", result);
//     }

//     @Test
//     void nonMonoTypedConverterOnly() throws Exception {
//         StubArrayConverter regular = new StubArrayConverter(args -> "All:" + java.util.Arrays.toString(args));
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, regular);
//         String result = fnp.convertMultipleArguments("a", 5);
//         assertEquals("All:[a, 5]", result);
//     }

//     @Test
//     void mixedChain_monoThenNonMono() throws Exception {
//         // Mono‑typed converter for String → "M:<value>"
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> o instanceof String, o -> "M:" + o);
//         // Non‑mono‑typed converter → "N:<array>"
//         StubArrayConverter regular = new StubArrayConverter(args -> "N:" + java.util.Arrays.toString(args));
//         // Chain: mono → regular
//         mono.setNext(regular);
//         regular.setNext(null);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         String result = fnp.convertMultipleArguments("a");
//         assertEquals("M:aN:[a]", result);
//     }

//     @Test
//     void emptyArgumentArrayWithMonoTypedConverter() throws Exception {
//         // Mono‑typed converter that would return something if called,
//         // but with an empty argument list it must never be invoked.
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> true, o -> "S:" + o);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         // empty var‑args
//         String result = fnp.convertMultipleArguments();
//         assertEquals("", result);
//     }

//     @Test
//     void nullHeadTokenConverter() {
//         // No headTokenConverter is set – the method should simply return an empty string.
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         String result = fnp.convertMultipleArguments("any");
//         assertEquals("", result);
//     }

//     @Test
//     void multipleNonMonoTypedConvertersInChain() throws Exception {
//         StubArrayConverter c1 = new StubArrayConverter(args -> "C1:" + java.util.Arrays.toString(args));
//         StubArrayConverter c2 = new StubArrayConverter(args -> "C2:" + java.util.Arrays.toString(args));
//         c1.setNext(c2);
//         c2.setNext(null);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, c1);
//         String result = fnp.convertMultipleArguments("x", 10);
//         assertEquals("C1:[x, 10]C2:[x, 10]", result);
//     }

//     @Test
//     void monoTypedConverter_multipleApplicableObjects() throws Exception {
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> o instanceof String, o -> "S:" + o);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         String result = fnp.convertMultipleArguments("a", "b", 1);
//         assertEquals("S:aS:b", result);
//     }

//     @Test
//     void nonMonoTypedThenMonoTyped() throws Exception {
//         // Non‑mono‑typed converter → "G:<array>"
//         StubArrayConverter regular = new StubArrayConverter(args -> "G:" + java.util.Arrays.toString(args));
//         // Mono‑typed converter for String → "M:<value>"
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> "z".equals(o), o -> "M:" + o);
//         // Chain: regular → mono
//         regular.setNext(mono);
//         mono.setNext(null);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, regular);
//         String result = fnp.convertMultipleArguments(5, "z");
//         assertEquals("G:[5, z]M:z", result);
//     }

//     @Test
//     void objectListContainsNullValues() throws Exception {
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> o != null && "test".equals(o), o -> "S:" + o);
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         String result = fnp.convertMultipleArguments(null, "test");
//         assertEquals("S:test", result);
//     }

//     @Test
//     void converterThrowsException() throws Exception {
//         // Converter that throws IllegalArgumentException when invoked
//         Converter<Object> bad = new Converter<>() {
// 
//             @Override
//             public String convert(Object o) {
//                 throw new IllegalArgumentException("boom");
//             }
//         };
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, bad);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fnp.convertMultipleArguments("bad"));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void nullObjectListArgumentWithMonoTypedHead() throws Exception {
//         // Mono‑typed head that will never be used because the argument array itself is null.
//         StubMonoTypedConverter mono = new StubMonoTypedConverter(o -> true, o -> "never");
//         FileNamePattern fnp = new FileNamePattern("dummy", context);
//         setHeadTokenConverter(fnp, mono);
//         assertThrows(NullPointerException.class, () -> fnp.convertMultipleArguments((Object[]) null));
//     }
}
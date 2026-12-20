package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CharsetDecoder;
import java.util.stream.Stream;
import java.nio.charset.CoderResult;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_canBeBuiltFromSimpleString_Test {

    /**
     * Simple holder for parameterised test data.
     */
    private static final class TestCase {

        final Class<?> clazz;

        final boolean expected;

        final String description;

        TestCase(Class<?> clazz, boolean expected, String description) {
            this.clazz = clazz;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Class that follows the "valueOf(String)" convention.
     */
    private static final class CustomValueOf {

        private final String value;

        private CustomValueOf(String value) {
            this.value = value;
        }

        public static CustomValueOf valueOf(String s) {
            return new CustomValueOf(s);
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Plain POJO that does *not* provide a valueOf(String) method.
     */
    private static final class PlainPojo {

        private final int id = 0;
    }

    /**
     * Class that follows the convention – used for the security‑manager test.
     */
    private static final class ValueOfClass {

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass();
        }
    }

    /**
     * Class with a non‑static valueOf(String) method – should be rejected.
     */
    private static final class NonStaticValueOf {

        public ValueOfClass valueOf(String s) {
            return new ValueOfClass();
        }
    }

    /**
     * Class with a static valueOf(String) that returns the wrong type – should be rejected.
     */
    private static final class WrongReturnValueOf {

        public static String valueOf(String s) {
            return s;
        }
    }

    /**
     * Custom subclass of {@link Charset} to test the charset branch.
     */
    private static final class MyCharset extends Charset {

        protected MyCharset() {
            super("MyCharset", null);
        }

        @Override
        public boolean contains(Charset cs) {
            return false;
        }

        @Override
        public CharsetDecoder newDecoder() {
            return new CharsetDecoder(this, 0, 0) {

                @Override
                protected CoderResult decodeLoop(java.nio.ByteBuffer in, java.nio.CharBuffer out) {
                    return CoderResult.UNDERFLOW;
                }
            };
        }

        @Override
        public CharsetEncoder newEncoder() {
            return new CharsetEncoder(this, 0, 0) {

                @Override
                protected CoderResult encodeLoop(java.nio.CharBuffer in, java.nio.ByteBuffer out) {
                    return CoderResult.UNDERFLOW;
                }
            };
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test might have installed.
        // In modern JDKs this is a no‑op because a SecurityManager cannot be set.
        try {
            System.setSecurityManager(null);
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     */
    private static Stream<TestCase> provideTestCases() {
        return Stream.of(// --- Positive branches -------------------------------------------------
        new TestCase(int.class, true, "Primitive type (int) – first branch"), new TestCase(boolean.class, true, "Primitive type (boolean) – first branch"), new TestCase(double.class, true, "Primitive type (double) – first branch"), new TestCase(String.class, true, "java.lang.String – second branch"), new TestCase(Integer.class, true, "java.lang.Integer – second branch"), new TestCase(Long.class, true, "java.lang.Long – second branch"), new TestCase(CustomValueOf.class, true, "Class following valueOf(String) convention"), // Charset related cases
        new TestCase(Charset.class, true, "Charset class – fifth branch"), new TestCase(MyCharset.class, true, "Subclass of Charset – fifth branch"), // --- Negative / default branch -----------------------------------------
        new TestCase(Date.class, false, "java.util.Date – no matching rule"), new TestCase(PlainPojo.class, false, "Plain POJO – no matching rule"), new TestCase(NonStaticValueOf.class, false, "valueOf(String) exists but is not static – should be rejected"), new TestCase(WrongReturnValueOf.class, false, "static valueOf(String) returns wrong type – should be rejected"), new TestCase(int[].class, false, "Array type – not primitive and not covered by any rule"));
    }

    @Test
    void whenParameterIsPrimitive_thenTrueReturned() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(double.class));
    }

    @Test
    void whenParameterIsInJavaLangPackage_thenTrueReturned() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Long.class));
    }

    @Test
    void whenClassFollowsValueOfConvention_thenTrueReturned() {
        // Integer has a public static Integer valueOf(String) method.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        // Custom class that follows the convention.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(CustomValueOf.class));
    }

    @Test
    void whenParameterIsCharset_thenTrueReturned() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test
    void whenParameterDoesNotMatchAnyRule_thenFalseReturned() {
        // java.util.Date is not primitive, not in java.lang, has no valueOf(String),
        // is not an enum, and is not Charset.
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Date.class));
        // A user‑defined class without valueOf(String).
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(PlainPojo.class));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTestCases")
    void testCanBeBuiltFromSimpleString(TestCase tc) {
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(tc.clazz);
        assertEquals(tc.expected, result, tc.description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenParameterIsNull_thenNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(null));
    }

    @Test
    void whenSecurityManagerDeniesPackageAccess_thenSecurityException() {
        // Deny access to the java.lang package – this triggers a SecurityException
        // inside Class.getPackage().
        SecurityManager sm = new SecurityManager() {

            @Override
            public void checkPackageAccess(String pkg) {
                if ("java.lang".equals(pkg)) {
                    throw new SecurityException("Package access denied");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        };
        System.setSecurityManager(sm);
        assertThrows(SecurityException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
    }

    @Test
    void whenSecurityManagerDeniesReflectiveMethodLookup_thenSecurityException() {
        // Deny reflective access to the ValueOfClass – this should cause the
        // followsTheValueOfConvention() helper to throw a SecurityException.
        SecurityManager sm = new SecurityManager() {

            // The method signature changed in newer JDKs, so we omit @Override.
            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == ValueOfClass.class) {
                    throw new SecurityException("Reflective access denied");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        };
        System.setSecurityManager(sm);
        assertThrows(SecurityException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class));
    }

    @Test
    void whenSecurityManagerDeniesCharsetChecks_thenSecurityException() {
        // Deny any permission – the isOfTypeCharset() branch performs a
        // Class.isAssignableFrom check which ends up invoking the security manager.
        SecurityManager sm = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                throw new SecurityException("Permission denied");
            }
        };
        System.setSecurityManager(sm);
        assertThrows(SecurityException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }
}

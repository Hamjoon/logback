package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_SBTest {

    // Simple hierarchy used for the tests
    public static class MyBase { }

    public static class MyNoArgImpl extends MyBase {
        public MyNoArgImpl() { }
    }

    public static class MyImpl extends MyBase {
        final String value;
        public MyImpl(String value) {
            this.value = value;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter()
            throws IncompatibleClassException, DynamicClassLoadingException {
        ClassLoader cl = OptionHelper.class.getClassLoader();

        // 1. No‑arg constructor (type == null)
        String noArgClassName = MyNoArgImpl.class.getName();
        Object noArgInstance = OptionHelper.instantiateByClassNameAndParameter(
                noArgClassName,
                MyBase.class,
                cl,
                null,
                null);
        assertTrue(noArgInstance instanceof MyBase);
        assertTrue(noArgInstance instanceof MyNoArgImpl);

        // 2. Constructor with a single parameter (type != null)
        String paramClassName = MyImpl.class.getName();
        String expectedValue = "hello‑world";
        Object paramInstance = OptionHelper.instantiateByClassNameAndParameter(
                paramClassName,
                MyBase.class,
                cl,
                String.class,
                expectedValue);
        assertTrue(paramInstance instanceof MyBase);
        assertTrue(paramInstance instanceof MyImpl);
        assertEquals(expectedValue, ((MyImpl) paramInstance).value);

        // 3. Incompatible super‑class should raise IncompatibleClassException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    noArgClassName,
                    String.class,          // not assignable from MyNoArgImpl
                    cl,
                    null,
                    null);
            fail("Expected IncompatibleClassException");
        } catch (IncompatibleClassException e) {
            // expected
        }

        // 4. Null class name should raise NullPointerException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    null,
                    MyBase.class,
                    cl,
                    null,
                    null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }

        // 5. Non‑existent class should raise DynamicClassLoadingException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    "non.existent.ClassName",
                    MyBase.class,
                    cl,
                    null,
                    null);
            fail("Expected DynamicClassLoadingException");
        } catch (DynamicClassLoadingException e) {
            // expected
        }
    }
}

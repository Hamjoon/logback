package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_instantiateByClassName_3_SBTest {

    // A simple class that implements ContextAware – used for the successful path.
    public static class Dummy implements ContextAware {
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    // A class that does NOT implement ContextAware – used for the incompatible‑class path.
    public static class NotContextAware { }

    @Test
    public void testInstantiateByClassName() {
        // ---------- successful instantiation ----------
        String dummyClassName = OptionHelper_instantiateByClassName_3_SBTest.Dummy.class.getName();
        Object obj = null;
        try {
            obj = OptionHelper.instantiateByClassName(
                    dummyClassName,
                    ContextAware.class,
                    this.getClass().getClassLoader());
        } catch (Exception e) {
            fail("Unexpected exception during successful instantiation: " + e);
        }
        assertNotNull("Object should not be null", obj);
        assertThat(obj, instanceOf(ContextAware.class));

        // ---------- incompatible class ----------
        String notCtxClassName = OptionHelper_instantiateByClassName_3_SBTest.NotContextAware.class.getName();
        try {
            OptionHelper.instantiateByClassName(
                    notCtxClassName,
                    ContextAware.class,
                    this.getClass().getClassLoader());
            fail("Expected IncompatibleClassException was not thrown");
        } catch (OptionHelper.IncompatibleClassException e) {
            // expected path – verify message contains the class name
            assertThat(e.getMessage(), containsString(notCtxClassName));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // ---------- class not found ----------
        String bogusClassName = "non.existent.FooBarBaz";
        try {
            OptionHelper.instantiateByClassName(
                    bogusClassName,
                    ContextAware.class,
                    this.getClass().getClassLoader());
            fail("Expected DynamicClassLoadingException was not thrown");
        } catch (OptionHelper.DynamicClassLoadingException e) {
            // expected path – verify message mentions the missing class
            assertThat(e.getMessage(), containsString(bogusClassName));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}

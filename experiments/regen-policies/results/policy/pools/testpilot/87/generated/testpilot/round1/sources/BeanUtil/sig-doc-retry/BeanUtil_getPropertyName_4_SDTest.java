package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SDTest {

    @Test
    public void testGetPropertyName() throws Exception {
        // A simple class that defines a variety of methods
        class Sample {
            public String getName() { return null; }
            public void setName(String name) {}
            public boolean isActive() { return false; }
            public String getURL() { return null; }
            public void setURL(String url) {}
            // Methods that look like bean methods but lack a property part
            public void get() {}
            public void set() {}
            public boolean is() { return false; }
            // Completely unrelated method
            public void notAGetter() {}
        }

        // Obtain Method objects via reflection
        Method mGetName   = Sample.class.getMethod("getName");
        Method mSetName   = Sample.class.getMethod("setName", String.class);
        Method mIsActive  = Sample.class.getMethod("isActive");
        Method mGetURL    = Sample.class.getMethod("getURL");
        Method mSetURL    = Sample.class.getMethod("setURL", String.class);
        Method mGet       = Sample.class.getMethod("get");
        Method mSet       = Sample.class.getMethod("set");
        Method mIs        = Sample.class.getMethod("is");
        Method mNotGetter = Sample.class.getMethod("notAGetter");

        // Positive cases – standard JavaBeans getters/setters
        assertEquals("name",   BeanUtil.getPropertyName(mGetName));
        assertEquals("name",   BeanUtil.getPropertyName(mSetName));
        assertEquals("active", BeanUtil.getPropertyName(mIsActive));
        assertEquals("URL",    BeanUtil.getPropertyName(mGetURL));
        assertEquals("URL",    BeanUtil.getPropertyName(mSetURL));

        // Negative cases – method name does not contain a property part
        // BeanUtil may return null or an empty string for such methods.
        String propGet = BeanUtil.getPropertyName(mGet);
        assertTrue(propGet == null || propGet.isEmpty());

        String propSet = BeanUtil.getPropertyName(mSet);
        assertTrue(propSet == null || propSet.isEmpty());

        String propIs = BeanUtil.getPropertyName(mIs);
        assertTrue(propIs == null || propIs.isEmpty());

        String propNotGetter = BeanUtil.getPropertyName(mNotGetter);
        assertTrue(propNotGetter == null || propNotGetter.isEmpty());
    }
}

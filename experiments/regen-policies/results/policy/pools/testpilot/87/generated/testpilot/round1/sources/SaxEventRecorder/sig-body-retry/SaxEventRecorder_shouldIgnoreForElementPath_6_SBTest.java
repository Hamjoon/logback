package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_SBTest {

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // create a minimal Context required by SaxEventRecorder
        Context context = new ContextBase();
        // instantiate the class under test using the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // access the protected method via reflection
        Method shouldIgnoreMethod = SaxEventRecorder.class
                .getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        shouldIgnoreMethod.setAccessible(true);

        // tags that should be ignored according to Logback's implementation
        assertTrue("configuration tag must be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "configuration"));
        assertTrue("included tag must be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "include"));

        // tags that must NOT be ignored
        assertFalse("appender tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "appender"));
        assertFalse("logger tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "logger"));
        assertFalse("any random tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "randomTag"));
    }
}

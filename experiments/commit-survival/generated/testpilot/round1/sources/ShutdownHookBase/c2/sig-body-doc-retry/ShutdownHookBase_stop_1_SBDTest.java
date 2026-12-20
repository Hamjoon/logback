package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.reset;

public class ShutdownHookBase_stop_1_SBDTest {

    @Test
    public void testStop() {
        // -----------------------------------------------------------------
        // 1. When the context is a ContextBase, its stop() method must be
        //    invoked.
        // -----------------------------------------------------------------
        ShutdownHookBase hookWithBase = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op for test purposes
            }
        };
        ContextBase mockBase = Mockito.mock(ContextBase.class);
        hookWithBase.setContext(mockBase);

        // invoke the protected stop() method via reflection because it is
        // protected in the original class.
        try {
            java.lang.reflect.Method stopMethod = ShutdownHookBase.class.getDeclaredMethod("stop");
            stopMethod.setAccessible(true);
            stopMethod.invoke(hookWithBase);
        } catch (Exception e) {
            fail("Reflection invocation of stop() failed: " + e);
        }

        // verify that ContextBase.stop() was called exactly once
        verify(mockBase, times(1)).stop();

        // -----------------------------------------------------------------
        // 2. When the context is NOT a ContextBase, no stop() should be called
        //    on the previous mock and no exception should be thrown.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ShutdownHookBase hookWithGeneric = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op for test purposes
            }
        };
        hookWithGeneric.setContext(mockContext);

        // reset the previous mock to ensure no stray interactions
        reset(mockBase);

        try {
            java.lang.reflect.Method stopMethod = ShutdownHookBase.class.getDeclaredMethod("stop");
            stopMethod.setAccessible(true);
            stopMethod.invoke(hookWithGeneric);
        } catch (Exception e) {
            fail("Reflection invocation of stop() on generic context failed: " + e);
        }

        // The generic Context does not have a stop() method, so the mockBase
        // should not have been interacted with.
        verifyNoInteractions(mockBase);
    }
}

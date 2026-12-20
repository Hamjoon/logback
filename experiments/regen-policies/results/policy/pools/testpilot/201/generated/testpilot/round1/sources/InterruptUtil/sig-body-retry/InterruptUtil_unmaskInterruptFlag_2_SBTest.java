package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.security.Permission;

import static org.junit.Assert.*;

public class InterruptUtil_unmaskInterruptFlag_2_SBTest {

    @Test
    public void testUnmaskInterruptFlag() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal behaviour – previouslyInterrupted == true → thread gets interrupted
        // --------------------------------------------------------------------
        Context ctxNormal = Mockito.mock(Context.class);
        InterruptUtil utilNormal = Mockito.spy(new InterruptUtil(ctxNormal));

        // set the private flag "previouslyInterrupted" to true
        Field flagField = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        flagField.setAccessible(true);
        flagField.setBoolean(utilNormal, true);

        // ensure no SecurityManager interferes
        System.setSecurityManager(null);

        // invoke the method under test
        utilNormal.unmaskInterruptFlag();

        // the current thread must now be marked as interrupted
        assertTrue("Thread should be interrupted", Thread.currentThread().isInterrupted());

        // clear the interrupt status for the next part of the test
        Thread.interrupted();

        // --------------------------------------------------------------------
        // 2. SecurityException path – SecurityManager prevents interrupt
        // --------------------------------------------------------------------
        Context ctxSec = Mockito.mock(Context.class);
        InterruptUtil utilSec = Mockito.spy(new InterruptUtil(ctxSec));
        flagField.setBoolean(utilSec, true); // previouslyInterrupted = true

        // install a SecurityManager that throws SecurityException on interrupt
        SecurityManager originalSM = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkAccess(Thread t) {
                if (t == Thread.currentThread()) {
                    throw new SecurityException("interrupt not allowed");
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });

        try {
            utilSec.unmaskInterruptFlag();

            // addError should have been called with the expected message and exception
            Mockito.verify(utilSec).addError(
                    Mockito.eq("Failed to interrupt current thread"),
                    Mockito.any(SecurityException.class));

            // the thread must NOT be marked as interrupted because the call failed
            assertFalse("Thread must not be interrupted after SecurityException",
                    Thread.currentThread().isInterrupted());
        } finally {
            // restore original SecurityManager
            System.setSecurityManager(originalSM);
        }

        // --------------------------------------------------------------------
        // 3. previouslyInterrupted == false – nothing should happen
        // --------------------------------------------------------------------
        Context ctxNoInterrupt = Mockito.mock(Context.class);
        InterruptUtil utilNoInterrupt = Mockito.spy(new InterruptUtil(ctxNoInterrupt));
        flagField.setBoolean(utilNoInterrupt, false); // previouslyInterrupted = false

        // no error should be logged
        utilNoInterrupt.unmaskInterruptFlag();
        Mockito.verify(utilNoInterrupt, Mockito.never()).addError(Mockito.anyString(), Mockito.any());

        // thread interrupt status must stay unchanged (still cleared)
        assertFalse("Thread must remain non‑interrupted when flag is false",
                Thread.currentThread().isInterrupted());
    }
}

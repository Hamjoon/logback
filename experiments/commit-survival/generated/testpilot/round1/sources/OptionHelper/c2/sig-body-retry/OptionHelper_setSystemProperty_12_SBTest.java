package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.security.Permission;
import java.security.SecurityException;
import java.util.PropertyPermission;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() {
        // Verify that the current JVM supports installing a SecurityManager.
        // On recent JDKs (e.g., 17+), setting a SecurityManager throws
        // UnsupportedOperationException because it is deprecated.
        boolean securityManagerSupported = true;
        try {
            // Try to install a no‑op SecurityManager and immediately remove it.
            System.setSecurityManager(new SecurityManager() {
                @Override public void checkPermission(Permission perm) { /* no‑op */ }
            });
            System.setSecurityManager(null);
        } catch (UnsupportedOperationException e) {
            securityManagerSupported = false;
        }
        Assume.assumeTrue("SecurityManager is not supported on this JVM", securityManagerSupported);

        // Mock ContextAware to capture error reporting
        ContextAware contextAware = Mockito.mock(ContextAware.class);

        // Keys used in the test
        final String allowedKey = "test.prop.success";
        final String deniedKey = "test.prop.fail";

        // Preserve the original SecurityManager (may be null)
        final SecurityManager originalSM = System.getSecurityManager();

        // Install a custom SecurityManager that throws SecurityException only for the denied key
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof PropertyPermission) {
                    PropertyPermission pp = (PropertyPermission) perm;
                    if (pp.getName().equals(deniedKey) && pp.getActions().contains("write")) {
                        throw new SecurityException("Denied for testing");
                    }
                }
                // delegate to the original manager if it existed
                if (originalSM != null) {
                    originalSM.checkPermission(perm);
                }
            }

            // Java 8+ also calls the two‑argument version; delegate to the one‑argument version
            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });

        try {
            // 1. Successful property set – no error should be reported
            OptionHelper.setSystemProperty(contextAware, allowedKey, "value1");
            Mockito.verify(contextAware, Mockito.never())
                    .addError(Mockito.anyString(), Mockito.any(Throwable.class));

            // 2. Property set that triggers SecurityException – error should be reported
            OptionHelper.setSystemProperty(contextAware, deniedKey, "value2");

            // Capture the arguments passed to addError
            ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<Throwable> excCaptor = ArgumentCaptor.forClass(Throwable.class);
            Mockito.verify(contextAware, Mockito.times(1))
                    .addError(msgCaptor.capture(), excCaptor.capture());

            String capturedMsg = msgCaptor.getValue();
            Throwable capturedExc = excCaptor.getValue();

            // Verify that the message mentions the denied key
            assertThat(capturedMsg, containsString(deniedKey));
            // Verify that the captured exception is a SecurityException
            assertThat(capturedExc, instanceOf(SecurityException.class));
            assertThat(capturedExc.getMessage(), containsString("Denied for testing"));
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSM);
        }
    }
}

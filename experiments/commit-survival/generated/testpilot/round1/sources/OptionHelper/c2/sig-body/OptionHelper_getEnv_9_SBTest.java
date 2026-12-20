package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getEnv_9_SBTest {

    /**
     * Tests {@link OptionHelper#getEnv(String)} for the three observable behaviours:
     * <ul>
     *   <li>returns the value of an existing environment variable</li>
     *   <li>returns {@code null} when the variable is not defined</li>
     *   <li>returns {@code null} when a {@link SecurityException} is thrown while accessing the environment</li>
     * </ul>
     */
    @Test
    public void testGetEnv() {
        // 1. Existing variable – use a variable that is almost always present.
        String existingKey = "PATH";
        String expected = System.getenv(existingKey);
        // Guard against the extremely unlikely case that PATH is not defined on the test machine.
        assertNotNull("Test environment must contain a PATH variable", expected);
        assertEquals("OptionHelper should return the same value as System.getenv for existing keys",
                expected, OptionHelper.getEnv(existingKey));

        // 2. Non‑existent variable – pick a random unlikely name.
        String missingKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("System.getenv should return null for a missing key", System.getenv(missingKey));
        assertNull("OptionHelper should return null for a missing key", OptionHelper.getEnv(missingKey));

        // 3. SecurityException path – install a SecurityManager that denies getenv.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new DenyGetEnvSecurityManager());
            // Any call now triggers a SecurityException inside OptionHelper#getEnv.
            assertNull("OptionHelper should return null when a SecurityException occurs",
                    OptionHelper.getEnv("ANY_KEY"));
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * A SecurityManager that throws a {@link SecurityException} for any
     * {@code RuntimePermission} whose name starts with {@code "getenv"}.
     */
    private static class DenyGetEnvSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(java.security.Permission perm) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, Object context) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11, java.security.AccessControlContext acc12) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11, java.security.AccessControlContext acc12, java.security.AccessControlContext acc13) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11, java.security.AccessControlContext acc12, java.security.AccessControlContext acc13, java.security.AccessControlContext acc14) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11, java.security.AccessControlContext acc12, java.security.AccessControlContext acc13, java.security.AccessControlContext acc14, java.security.AccessControlContext acc15) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm, java.security.AccessControlContext ctx, java.security.DomainCombiner dc, java.security.AccessControlContext acc, java.security.AccessControlContext acc2, java.security.AccessControlContext acc3, java.security.AccessControlContext acc4, java.security.AccessControlContext acc5, java.security.AccessControlContext acc6, java.security.AccessControlContext acc7, java.security.AccessControlContext acc8, java.security.AccessControlContext acc9, java.security.AccessControlContext acc10, java.security.AccessControlContext acc11, java.security.AccessControlContext acc12, java.security.AccessControlContext acc13, java.security.AccessControlContext acc14, java.security.AccessControlContext acc15, java.security.AccessControlContext acc16) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // The default checkPermission is called for most operations.
            // We only care about RuntimePermission with name starting with "getenv".
            if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv")) {
                throw new SecurityException("Access to environment variables is denied by test SecurityManager");
            }
        }
    }
}

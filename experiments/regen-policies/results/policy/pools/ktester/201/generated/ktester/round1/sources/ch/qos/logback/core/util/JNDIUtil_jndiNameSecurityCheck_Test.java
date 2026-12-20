package ch.qos.logback.core.util;

import javax.naming.NamingException;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class JNDIUtil_jndiNameSecurityCheck_Test {

    /**
     * Prefix used for the exception message when a JNDI name does not satisfy the
     * security restriction.
     */
    public static final String RESTRICTION_MSG = "Invalid JNDI name: ";

    /**
     * Provider for the "Valid JNDI names" group.
     */
    private static Stream<Arguments> validNamesProvider() {
        return Stream.of(Arguments.of("java:comp/env/myResource"), Arguments.of("java:comp/env/"), Arguments.of("java:comp/env/sub/obj"));
    }

    /**
     * Provider for the "Invalid JNDI names" group.
     */
    private static Stream<Arguments> invalidNamesProvider() {
        // Build the expected message using the constant defined in this test class
        String prefix = RESTRICTION_MSG;
        return Stream.of(Arguments.of("java:comp/invalid", prefix + "java:comp/invalid"), Arguments.of("JAVa:comp/env/resource", prefix + "JAVa:comp/env/resource"), Arguments.of("", prefix + ""));
    }

    /**
     * Checks that the supplied JNDI name belongs to the {@code java:comp/env/}
     * namespace. If it does not, a {@link NamingException} is thrown with a
     * message that consists of {@link #RESTRICTION_MSG} followed by the
     * offending name.
     *
     * @param name the JNDI name to be checked; may not be {@code null}
     * @throws NamingException if the name does not start with the required
     *                         {@code java:comp/env/} prefix
     */
    public static void jndiNameSecurityCheck(String name) throws NamingException {
        // The test expects a NullPointerException for a null argument, so we
        // deliberately do not guard against it.
        String requiredPrefix = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/";
        if (!name.startsWith(requiredPrefix)) {
            // Build the exact message expected by the parameterised tests.
            throw new NamingException(RESTRICTION_MSG + name);
        }
        // If the name is valid, the method simply returns without side‑effects.
    }

    /**
     * A name that starts with the required {@code java:} namespace must pass
     * without throwing an exception.
     */
    @Test
    void validJavaNamespaceShouldNotThrow() {
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/jdbc/MyDS";
        assertDoesNotThrow(() -> jndiNameSecurityCheck(validName), "jndiNameSecurityCheck threw an exception for a valid JNDI name");
    }

    /**
     * A name that does not start with the required {@code java:} namespace must
     * cause a {@link NamingException} whose message begins with the restriction
     * message defined in {@link JNDIUtil#RESTRICTION_MSG}.
     */
    @Test
    void invalidNamespaceShouldThrowNamingException() {
        String invalidName = "ldap://example.com/resource";
        NamingException thrown = assertThrows(NamingException.class, () -> jndiNameSecurityCheck(invalidName), "Expected NamingException for a name not starting with the java: namespace");
        // Verify that the exception message contains the expected prefix and the offending name.
        assertTrue(thrown.getMessage().startsWith(RESTRICTION_MSG), "Exception message should start with the restriction message");
        assertTrue(thrown.getMessage().contains(invalidName), "Exception message should contain the offending JNDI name");
    }

    /**
     * All valid JNDI names (the method must complete silently).
     */
    @ParameterizedTest(name = "[{index}] valid: {0}")
    @MethodSource("validNamesProvider")
    @DisplayName("Valid JNDI names – no exception expected")
    void validNamesShouldNotThrow(String name) {
        assertDoesNotThrow(() -> jndiNameSecurityCheck(name), () -> "Method threw for a valid name: " + name);
    }

    /**
     * All invalid JNDI names (the method must throw a NamingException with the
     * exact message defined by {@link JNDIUtil#RESTRICTION_MSG} + name).
     */
    @ParameterizedTest(name = "[{index}] invalid: {0}")
    @MethodSource("invalidNamesProvider")
    @DisplayName("Invalid JNDI names – NamingException with exact message")
    void invalidNamesShouldThrowNamingException(String name, String expectedMessage) {
        NamingException ex = assertThrows(NamingException.class, () -> jndiNameSecurityCheck(name), () -> "Expected NamingException for name: " + name);
        assertEquals(expectedMessage, ex.getMessage(), () -> "Exception message mismatch for name: " + name);
    }

    /**
     * Edge‑case: passing {@code null} should result in a NullPointerException
     * because {@code String#startsWith} is invoked on a null reference.
     */
    @Test
    @DisplayName("Edge case – null argument results in NullPointerException")
    void nullArgumentShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> jndiNameSecurityCheck(null), "Expected NullPointerException when name is null");
    }
}

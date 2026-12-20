package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isNeedClientAuth_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The configuration extends ContextAwareBase, so a context is required for normal operation.
        configuration.setContext(new ContextBase());
    }

    /**
     * Parameter provider for the basic {@code setNeedClientAuth} cases.
     *
     * @return a stream of arguments: value to set and the expected result from {@code isNeedClientAuth()}
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> needClientAuthProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Boolean.TRUE, Boolean.TRUE, "Setting needClientAuth to TRUE should be reflected."), org.junit.jupiter.params.provider.Arguments.of(Boolean.FALSE, Boolean.FALSE, "Setting needClientAuth to FALSE should be reflected."), org.junit.jupiter.params.provider.Arguments.of(null, null, "Explicitly setting needClientAuth to null should reset the field."));
    }

    @Test
    void whenNeedClientAuthIsSetToTrue_isNeedClientAuthReturnsTrue() {
        // given
        configuration.setNeedClientAuth(Boolean.TRUE);
        // when
        Boolean result = configuration.isNeedClientAuth();
        // then
        assertTrue(result, "isNeedClientAuth() should return true after setting needClientAuth to true");
    }

    @Test
    void whenNeedClientAuthIsSetToFalse_isNeedClientAuthReturnsFalse() {
        // given
        configuration.setNeedClientAuth(Boolean.FALSE);
        // when
        Boolean result = configuration.isNeedClientAuth();
        // then
        assertFalse(result, "isNeedClientAuth() should return false after setting needClientAuth to false");
    }

    @Test
    void whenNeedClientAuthIsNotSet_isNeedClientAuthReturnsNull() {
        // given: no call to setNeedClientAuth
        // when
        Boolean result = configuration.isNeedClientAuth();
        // then
        assertNull(result, "A newly instantiated SSLParametersConfiguration should have needClientAuth == null before any configuration.");
    }

    @ParameterizedTest(name = "[{index}] setNeedClientAuth({0}) → isNeedClientAuth() == {1}")
    @MethodSource("needClientAuthProvider")
    void whenSettingNeedClientAuth_isNeedClientAuthReturnsExpected(Boolean setValue, Boolean expected, String description) {
        // given
        configuration.setNeedClientAuth(setValue);
        // when
        Boolean result = configuration.isNeedClientAuth();
        // then
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    @Test
    void whenNeedClientAuthIsOverridden_lastCallWins() {
        // given: first set to TRUE
        configuration.setNeedClientAuth(Boolean.TRUE);
        // and then overridden to FALSE
        configuration.setNeedClientAuth(Boolean.FALSE);
        // when
        Boolean result = configuration.isNeedClientAuth();
        // then
        assertEquals(Boolean.FALSE, result, "When setNeedClientAuth(TRUE) is called first and then setNeedClientAuth(FALSE), the last call wins.");
    }

    @Test
    void wantClientAuthDoesNotAffectNeedClientAuth() {
        // given: needClientAuth is TRUE
        configuration.setNeedClientAuth(Boolean.TRUE);
        // when: we change wantClientAuth to FALSE (should not impact needClientAuth)
        configuration.setWantClientAuth(Boolean.FALSE);
        // then
        Boolean needResult = configuration.isNeedClientAuth();
        assertEquals(Boolean.TRUE, needResult, "Changing wantClientAuth must not affect the needClientAuth flag; it should remain TRUE.");
    }
}
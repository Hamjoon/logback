package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    @Test
    @DisplayName("When password is not set, getPassword() should return the default keystore password")
    void shouldReturnDefaultPasswordWhenNoneSet() {
        // given – factoryBean created in @BeforeEach, no password set
        // when
        String actual = factoryBean.getPassword();
        // then
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, actual, "Expected default password when none is configured");
    }

    @Test
    @DisplayName("When password is set, getPassword() should return the configured value")
    void shouldReturnConfiguredPassword() {
        // given
        String customPassword = "mySecretPassphrase";
        factoryBean.setPassword(customPassword);
        // when
        String actual = factoryBean.getPassword();
        // then
        assertEquals(customPassword, actual, "Expected the password that was explicitly configured");
    }

    /**
     * Scenario: the password is set to an empty string.
     * Expected behaviour: the method returns the empty string (it does not treat it as {@code null}).
     */
    @Test
    @DisplayName("When password is set to empty string, getPassword() should return empty string")
    void shouldReturnEmptyStringWhenPasswordIsEmpty() {
        // given
        factoryBean.setPassword("");
        // when
        String actual = factoryBean.getPassword();
        // then
        assertEquals("", actual, "Expected empty string when password is set to empty");
    }
}
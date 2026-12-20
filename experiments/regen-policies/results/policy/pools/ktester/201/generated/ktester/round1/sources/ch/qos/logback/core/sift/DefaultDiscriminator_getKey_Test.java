package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class DefaultDiscriminator_getKey_Test {

    /**
     * Instance under test – we use {@code String} as the generic type argument.
     */
    private DefaultDiscriminator<String> discriminator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        discriminator = new DefaultDiscriminator<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference (not strictly necessary but keeps the pattern clear).
        discriminator = null;
    }

    @Test
    @DisplayName("getKey() should always return the constant DEFAULT value")
    void testGetKeyReturnsDefault() {
        // Given – the discriminator instance is already created in @BeforeEach
        // When
        String key = discriminator.getKey();
        // Then
        assertEquals("default", key, "DefaultDiscriminator#getKey() must return the constant \"default\"");
    }

    @Test
    @DisplayName("Repeated calls to getKey() must consistently return the same constant")
    void testGetKeyIsStateless() {
        // Call getKey() multiple times and collect the results.
        String first = discriminator.getKey();
        String second = discriminator.getKey();
        String third = discriminator.getKey();
        // All returned values must be equal to the defined constant.
        assertEquals("default", first, "First call should return \"default\"");
        assertEquals("default", second, "Second call should return \"default\"");
        assertEquals("default", third, "Third call should return \"default\"");
        // Additionally, ensure all three references are equal (they are the same String instance).
        assertSame(first, second, "Returned String instances should be the same (stateless)");
        assertSame(second, third, "Returned String instances should be the same (stateless)");
    }
}

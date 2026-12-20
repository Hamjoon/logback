package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class DefaultDiscriminator_getKey_Test {

    /**
     * Instance under test – created once per test method.
     */
    private DefaultDiscriminator<String> discriminator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        discriminator = new DefaultDiscriminator<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference.
        discriminator = null;
    }

    /**
     * Supplies discriminators with different generic parameters.
     */
    static Stream<DefaultDiscriminator<?>> discriminatorProvider() {
        return Stream.of(new DefaultDiscriminator<String>(), new DefaultDiscriminator<Integer>(), new DefaultDiscriminator<Object>());
    }

    @Test
    @DisplayName("getKey() should always return the constant DEFAULT value")
    void testGetKeyReturnsDefault() {
        // When
        String key = discriminator.getKey();
        // Then
        assertEquals(DefaultDiscriminator.DEFAULT, key, "The getKey() method must return the DEFAULT constant value");
    }

    @Test
    @DisplayName("DEFAULT constant must equal the literal \"default\"")
    void testDefaultConstantValue() {
        assertEquals("default", DefaultDiscriminator.DEFAULT, "The DEFAULT constant should be the literal string \"default\"");
    }

    /**
     * Parameterized test that creates discriminators with different generic
     * type arguments and verifies that {@code getKey()} still returns the
     * constant {@code DEFAULT}.
     */
    @ParameterizedTest(name = "[{index}] Discriminator type: {0}")
    @MethodSource("discriminatorProvider")
    @DisplayName("getKey() returns DEFAULT for various generic types")
    void testGetKeyWithVariousGenerics(DefaultDiscriminator<?> disc) {
        assertEquals(DefaultDiscriminator.DEFAULT, disc.getKey(), "getKey() must return DEFAULT regardless of generic type");
    }

    @Test
    @DisplayName("Attempting to modify DEFAULT via reflection does not affect getKey()")
    void testDefaultIsImmutableEvenWhenReflectionIsUsed() throws Exception {
        // Capture the original value.
        String original = DefaultDiscriminator.DEFAULT;
        // Obtain the static field.
        Field field = DefaultDiscriminator.class.getDeclaredField("DEFAULT");
        field.setAccessible(true);
        // Try to change the value via reflection.
        // In modern JVMs the field is final, so this operation will throw
        // an IllegalAccessException. We catch it and simply verify that the
        // value observed through getKey() is unchanged.
        try {
            field.set(null, "tampered");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected on recent JDKs – the field is effectively immutable.
        }
        // Verify that getKey() still returns the original constant.
        assertEquals(original, discriminator.getKey(), "Even after a reflection attempt, getKey() must return the original DEFAULT value");
    }
}

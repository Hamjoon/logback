package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultDiscriminator_getKey_Test {

    private DefaultDiscriminator<String> discriminator;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test.
        discriminator = new DefaultDiscriminator<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        discriminator = null;
    }

    @Test
    void getKey_returnsDefaultConstant() {
        // given – the discriminator is already created in @BeforeEach
        // when
        String key = discriminator.getKey();
        // then
        assertEquals(DefaultDiscriminator.DEFAULT, key, "The getKey() method should return the DEFAULT constant value.");
    }

    /**
     * Verify that consecutive calls to {@code getKey()} consistently return the same
     * constant value. This ensures the method does not depend on mutable state.
     */
    @Test
    void getKey_consecutiveCallsReturnSameValue() {
        // first call
        String first = discriminator.getKey();
        // second call
        String second = discriminator.getKey();
        // third call (extra sanity check)
        String third = discriminator.getKey();
        // all calls must yield the same constant
        assertAll(() -> assertEquals(DefaultDiscriminator.DEFAULT, first, "First call should return DEFAULT constant."), () -> assertEquals(DefaultDiscriminator.DEFAULT, second, "Second call should return the same DEFAULT constant."), () -> assertEquals(DefaultDiscriminator.DEFAULT, third, "Third call should also return the same DEFAULT constant."), () -> assertEquals(first, second, "First and second results must be equal."), () -> assertEquals(second, third, "Second and third results must be equal."));
    }
}

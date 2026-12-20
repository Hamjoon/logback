import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultDiscriminator_getDiscriminatingValue_Test {

//     private DefaultDiscriminator<String> discriminator;

    /**
     * An object whose {@code toString()} throws an exception.
     * Used to verify that {@code getDiscriminatingValue} never calls {@code toString()}.
     */
    static class ExceptionThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException("toString should never be called");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
//         discriminator = new DefaultDiscriminator<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required)
        discriminator = null;
    }

    private static Stream<Arguments> provideVariousInputs() {
        return Stream.of(Arguments.of(123), Arguments.of("testString"), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new ExceptionThrowingObject()));
    }

//     @Test
//     void getDiscriminatingValue_ShouldReturnDefault_WhenInputIsNull() {
//         // given
//         String input = null;
//         // when
//         String result = discriminator.getDiscriminatingValue(input);
//         // then
//         assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value should always be the constant DEFAULT");
//     }

//     @Test
//     void getDiscriminatingValue_ShouldReturnDefault_WhenInputIsNonNull() {
//         // given
//         String input = "anyString";
//         // when
//         String result = discriminator.getDiscriminatingValue(input);
//         // then
//         assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value should always be the constant DEFAULT");
//     }

//     @ParameterizedTest(name = "[{index}] getDiscriminatingValue should return DEFAULT for input: {0}")
//     @MethodSource("provideVariousInputs")
//     void getDiscriminatingValue_ShouldReturnDefault_ForVariousInputs(Object input) {
//         // Using a raw discriminator so that any Object type can be supplied
//         @SuppressWarnings("rawtypes")
//         DefaultDiscriminator rawDiscriminator = new DefaultDiscriminator();
//         // when
//         String result = rawDiscriminator.getDiscriminatingValue(input);
//         // then
//         assertEquals(DefaultDiscriminator.DEFAULT, result, "Regardless of the input type/value, the method must return the constant DEFAULT");
//     }

//     @Test
//     void getDiscriminatingValue_ShouldReturnExactDefaultReference() {
//         // given
//         // value does not matter
//         String input = null;
//         // when
//         String result = discriminator.getDiscriminatingValue(input);
//         // then
//         assertSame(DefaultDiscriminator.DEFAULT, result, "The returned string should be the exact same reference as the static DEFAULT constant");
//     }
}
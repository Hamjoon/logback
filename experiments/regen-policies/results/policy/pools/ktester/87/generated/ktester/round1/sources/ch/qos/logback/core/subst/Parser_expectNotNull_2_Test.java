package ch.qos.logback.core.subst;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
/* JUnit 5 assertion static imports */
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Parser_expectNotNull_2_Test {

    private Parser parser;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a Parser with an empty token list – the list itself is not
        // used by expectNotNull, we only need a Parser instance.
//         List<Parser.Token> emptyList = new ArrayList<>();
        parser = new Parser(emptyList);
    }

    @AfterEach
    void teardownAfterEach() {
        parser = null;
    }

    /**
     * Supplies all test cases for {@link #expectNotNull_VariousScenarios}.
     */
//     private static Stream<Arguments> provideExpectNotNullCases() {
//         // a non‑null token – we can use a Mockito mock because the method only
//         // checks for nullity.
//         Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
//         String baseMsg = "All tokens consumed but was expecting ";
//         return Stream.of(// basic cases
//         Arguments.of(null, "some token", true, baseMsg + "\"some token\""), Arguments.of(nonNullToken, "any", false, null), // description edge cases
//         Arguments.of(null, null, true, baseMsg + "\"null\""), Arguments.of(null, "", true, baseMsg + "\"\""), Arguments.of(null, "Token \"xyz\" not found", true, baseMsg + "\"Token \\\"xyz\\\" not found\""), Arguments.of(null, "Special chars !@#$%^&*()_+[]{}|;:',.<>?", true, baseMsg + "\"Special chars !@#$%^&*()_+[]{}|;:',.<>?\""), // long‑string stress test (marker)
//         Arguments.of(null, "a".repeat(1000), true, "LONG:"), // non‑null token with various expected descriptions – should NOT throw
//         Arguments.of(nonNullToken, null, false, null), Arguments.of(nonNullToken, "", false, null), Arguments.of(nonNullToken, "Random description with spaces and tabs\t", false, null), // special characters in description
//         Arguments.of(null, "\n", true, baseMsg + "\"\\n\""), Arguments.of(null, "😀", true, baseMsg + "\"😀\""), Arguments.of(null, "backslash \\", true, baseMsg + "\"backslash \\\\\""), Arguments.of(null, "   ", true, baseMsg + "\"   \""), Arguments.of(null, "\tTabbed", true, baseMsg + "\"\\tTabbed\""));
//     }

//     @Test
//     @DisplayName("expectNotNull does not throw when token is non‑null")
//     void expectNotNull_WithNonNullToken_DoesNotThrow() {
//         // given
//         Parser.Token token = Mockito.mock(Parser.Token.class);
//         String expectedDescription = "any description";
//         // when / then
//         assertDoesNotThrow(() -> parser.expectNotNull(token, expectedDescription));
//     }

//     @Test
//     @DisplayName("expectNotNull throws IllegalArgumentException when token is null")
//     void expectNotNull_WithNullToken_ThrowsIllegalArgumentException() {
//         // given
//         Parser.Token token = null;
//         String expectedDescription = "}";
//         // when
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expectedDescription));
//         // then
//         assertTrue(thrown.getMessage().contains(expectedDescription), "Exception message should contain the expected token description");
//     }

    /**
     * Parameterized test that iterates over all cases defined in the JSON matrix.
     */
//     @ParameterizedTest(name = "[{index}] token={0}, expected={1}")
//     @MethodSource("provideExpectNotNullCases")
//     void expectNotNull_VariousScenarios(Parser.Token token, String expectedDesc, boolean shouldThrow, String messageSpec) {
//         if (shouldThrow) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expectedDesc), "Method should throw IllegalArgumentException when token is null");
//             // For the long‑string stress test we only check the full payload.
//             if (messageSpec != null && messageSpec.startsWith("LONG:")) {
//                 String prefix = "All tokens consumed but was expecting \"";
//                 String longPayload = "a".repeat(1000);
//                 String expectedMessage = prefix + longPayload + "\"";
//                 assertEquals(expectedMessage, ex.getMessage(), "Exception message must contain the full 1000‑character payload");
//             } else {
//                 assertEquals(messageSpec, ex.getMessage(), "Exception message does not match the expected format");
//             }
//         } else {
//             assertDoesNotThrow(() -> parser.expectNotNull(token, expectedDesc), "Method must not throw when token is non‑null, regardless of the expected description");
//         }
//     }
}
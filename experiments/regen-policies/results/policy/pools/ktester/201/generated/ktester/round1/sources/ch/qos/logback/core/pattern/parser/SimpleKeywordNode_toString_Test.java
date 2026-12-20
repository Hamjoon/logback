package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.*;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_toString_Test {

    /**
     * The node under test – a Mockito spy so we can stub the protected {@code printNext()} method.
     */
    private SimpleKeywordNode spyNode;

    /**
     * A constant used as the node's value in all tests.
     */
    private static final String VALUE = "VAL";

    /**
     * The string that the stubbed {@code printNext()} method will return.
     */
    private static final String NEXT_STUB = "[next]";

    /**
     * Constant used for the stubbed {@code printNext()} result when not overridden.
     */
    private static final String DEFAULT_NEXT_STUB = "[next]";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and wrap it with a Mockito spy.
        SimpleKeywordNode realNode = new SimpleKeywordNode(VALUE);
        spyNode = spy(realNode);
        // Stub the protected printNext() method to return a deterministic value.
        // Use lenient stubbing because not every test method uses {@code spyNode}.
        lenient().when(spyNode.printNext()).thenReturn(NEXT_STUB);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy reference – not strictly necessary but keeps the test state clean.
        spyNode = null;
    }

    /**
     * Provides a stream of arguments for the parameterized test.
     * Each argument consists of:
     * <ul>
     *   <li>value – the node's value (may be {@code null})</li>
     *   <li>formatInfo – the string that the mocked {@code FormatInfo#toString()} should return (may be {@code null})</li>
     *   <li>optionList – the list to set (may be {@code null}, an empty list, a regular list, or a special marker for the throwing list)</li>
     *   <li>printNextResult – the value that {@code printNext()} should return (may be {@code null})</li>
     *   <li>expected – the exact string expected from {@code toString()} or the fully‑qualified name of an exception that must be thrown</li>
     *   <li>description – a human readable description (used only for readability in the source)</li>
     * </ul>
     */
    private static Stream<Arguments> toStringCases() {
        return Stream.of(// OptionList is null
        Arguments.of("msg", "fmt", null, "NEXT", "KeyWord(msg,fmt)NEXT", "When optionList is null the toString() method should build the string without the options part and concatenate the result of printNext()."), // OptionList is empty
        Arguments.of("msg", "fmt", Collections.emptyList(), "", "KeyWord(msg, fmt,[])", "When optionList is an empty list the toString() method should include the empty list representation \"[]\" and still respect the extra space after the comma before formatInfo."), // OptionList has multiple entries
        Arguments.of("msg", "fmt", Arrays.asList("opt1", "opt2"), "TAIL", "KeyWord(msg, fmt,[opt1, opt2])TAIL", "When optionList contains elements the toString() method should embed the list's toString() representation between formatInfo and the closing parenthesis, then append printNext() output."), // Value is null
        Arguments.of(null, "fmt", null, "NEXT", "KeyWord(null,fmt)NEXT", "When the keyword value is null the toString() should embed the literal \"null\" for the value while handling a null optionList and appending printNext() output."), // FormatInfo is null
        Arguments.of("msg", null, null, "", "KeyWord(msg,null)", "When formatInfo is null the string should contain the literal \"null\" for formatInfo and no trailing printNext() text."), // PrintNext returns null
        Arguments.of("msg", "fmt", null, null, "KeyWord(msg,fmt)null", "If printNext() returns null the method should append the literal \"null\" after the keyword representation."), // OptionList contains null element
        Arguments.of("msg", "fmt", Arrays.asList("opt1", null, "opt3"), "", "KeyWord(msg, fmt,[opt1, null, opt3])", "A non‑null optionList that includes a null entry should render the list using Java's List.toString(), showing \"null\" for the missing element."), // OptionList with commas and spaces
        Arguments.of("msg", "fmt", Arrays.asList("a,b", "c d"), "", "KeyWord(msg, fmt,[a,b, c d])", "Elements containing commas or spaces are displayed exactly as they appear in the list's toString() output."), // Large option list
        Arguments.of("msg", "fmt", Arrays.asList("opt0", "opt1", "opt2", "opt3", "opt4", "opt5", "opt6", "opt7", "opt8", "opt9"), "TAIL", "KeyWord(msg, fmt,[opt0, opt1, opt2, opt3, opt4, opt5, opt6, opt7, opt8, opt9])TAIL", "Verifies that toString() correctly concatenates a long option list and still appends the result of printNext()."), // All nulls
        Arguments.of(null, null, null, null, "KeyWord(null,null)null", "When every field that influences toString() is null, the method should produce \"KeyWord(null,null)\" followed by the literal \"null\" from printNext()."), // OptionList with empty string element
        Arguments.of("msg", "fmt", Collections.singletonList(""), "", "KeyWord(msg, fmt,[])", "A list containing a single empty string renders as an empty pair of brackets, identical to an empty list."), // OptionList with special Unicode characters
        Arguments.of("msg", "fmt", Arrays.asList("Ω", "漢字", "😊"), "", "KeyWord(msg, fmt,[Ω, 漢字, 😊])", "Ensures that Unicode characters inside optionList are preserved unchanged in the toString() output."), // OptionList toString throws RuntimeException
        Arguments.of("msg", "fmt", "ThrowingListInstance", "", RuntimeException.class.getName(), "When optionList is a non‑null List whose toString() implementation throws a RuntimeException, SimpleKeywordNode.toString() should propagate that exception."));
    }

    @Test
    @DisplayName("toString() without options should contain value, formatInfo and the stubbed next string")
    void toString_withoutOptions_returnsExpectedRepresentation() {
        // GIVEN – option list is left as null (the default state)
        // WHEN
        String result = spyNode.toString();
        // THEN – the result must start with the keyword header, contain the value,
        // include a comma after the value (formatInfo may be empty), and end with the stubbed next string.
        assertTrue(result.startsWith("KeyWord(" + VALUE + ","), "Result should start with the keyword header");
        assertTrue(result.endsWith(NEXT_STUB), "Result should end with the stubbed next string");
        // The formatInfo field is defined in the superclass; we cannot reliably assert its exact value,
        // but we can assert that there is exactly one comma before the closing parenthesis when options are absent.
        int openingParen = result.indexOf('(');
        int closingParen = result.indexOf(')');
        assertTrue(openingParen >= 0 && closingParen > openingParen, "Result must contain a balanced pair of parentheses");
        String insideParen = result.substring(openingParen + 1, closingParen);
        // When options are null we expect exactly two comma‑separated parts: value and formatInfo.
        assertEquals(2, insideParen.split(",").length, "When options are null the inside of parentheses should contain exactly two parts");
    }

    @Test
    @DisplayName("toString() with options should include the option list in the expected format")
    void toString_withOptions_returnsExpectedRepresentation() {
        // GIVEN
        List<String> options = Arrays.asList("opt1", "opt2");
        spyNode.setOptions(options);
        // WHEN
        String result = spyNode.toString();
        // THEN – the result must contain the option list representation and the stubbed next string.
        assertTrue(result.startsWith("KeyWord(" + VALUE + ", "), "Result should start with the keyword header and a space after the first comma");
        assertTrue(result.contains(options.toString()), "Result should contain the string representation of the option list");
        assertTrue(result.endsWith(NEXT_STUB), "Result should end with the stubbed next string");
        // Verify the exact ordering inside the parentheses:
        // "KeyWord(VALUE, <formatInfo>,[opt1, opt2])"
        int openingParen = result.indexOf('(');
        int closingParen = result.indexOf(')');
        assertTrue(openingParen >= 0 && closingParen > openingParen, "Result must contain a balanced pair of parentheses");
        String insideParen = result.substring(openingParen + 1, closingParen);
        // Expected pattern: value, <formatInfo>,[opt1, opt2]
        String[] parts = insideParen.split(",", 3);
        assertEquals(3, parts.length, "When options are present there should be three comma‑separated parts");
        assertEquals(VALUE, parts[0].trim(), "First part must be the node value");
        // The second part is the formatInfo – we cannot assert its concrete value, only that it exists.
        assertFalse(parts[1].isEmpty(), "Second part (formatInfo) should not be empty");
        assertEquals(options.toString(), parts[2].trim(), "Third part must be the string representation of the option list");
    }

    /**
     * Parameterized test that builds a {@link SimpleKeywordNode} according to the
     * supplied parameters, invokes {@code toString()}, and asserts the expected
     * outcome (either a string or an exception).
     */
    @ParameterizedTest(name = "{5}")
    @MethodSource("toStringCases")
    void testToString(String value, String formatInfoString, Object optionListSpec, String printNextResult, String expected, String description) throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Create the real node (using the supplied value) and wrap it with a spy.
        // --------------------------------------------------------------------
        SimpleKeywordNode realNode = new SimpleKeywordNode(value);
        SimpleKeywordNode node = spy(realNode);
        // --------------------------------------------------------------------
        // 2️⃣  Stub the protected printNext() method.
        // --------------------------------------------------------------------
        doReturn(printNextResult).when(node).printNext();
        // --------------------------------------------------------------------
        // 3️⃣  Set the protected 'formatInfo' field via reflection.
        // --------------------------------------------------------------------
        Field formatInfoField = FormattingNode.class.getDeclaredField("formatInfo");
        formatInfoField.setAccessible(true);
        if (formatInfoString != null) {
            // Mock a FormatInfo whose toString() returns the desired string.
            ch.qos.logback.core.pattern.FormatInfo mockedFormatInfo = mock(ch.qos.logback.core.pattern.FormatInfo.class);
            when(mockedFormatInfo.toString()).thenReturn(formatInfoString);
            formatInfoField.set(node, mockedFormatInfo);
        } else {
            formatInfoField.set(node, null);
        }
        // --------------------------------------------------------------------
        // 4️⃣  Configure the option list according to the spec.
        // --------------------------------------------------------------------
        if (optionListSpec instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) optionListSpec;
            node.setOptions(list);
        } else if ("ThrowingListInstance".equals(optionListSpec)) {
            // Create a List whose toString() throws a RuntimeException.
            List<String> throwingList = new AbstractList<String>() {

                @Override
                public String get(int index) {
                    return null;
                }

                @Override
                public int size() {
                    return 0;
                }

                @Override
                public String toString() {
                    throw new RuntimeException("forced");
                }
            };
            node.setOptions(throwingList);
        }
        // else leave options as null
        // --------------------------------------------------------------------
        // 5️⃣  Execute and verify.
        // --------------------------------------------------------------------
        if (expected.equals(RuntimeException.class.getName())) {
            // Expect the exception to propagate.
            RuntimeException ex = assertThrows(RuntimeException.class, node::toString, "Expected toString() to propagate RuntimeException from optionList.toString()");
            assertEquals("forced", ex.getMessage(), "Exception message should match the one thrown by the list");
        } else {
            // Normal string result.
            String actual = node.toString();
            assertEquals(expected, actual, () -> "Unexpected toString() output for case: " + description);
        }
    }
}

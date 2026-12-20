package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.pattern.FormatInfo;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_toString_Test {

    // -----------------------------------------------------------------------
    @Mock
    private FormatInfo // the formatInfo used by the node
    formatInfo;

    private static final String VALUE = "value";

    private static final String NEXT_STRING = "NEXT";

    @BeforeEach
    void setupBeforeEach() {
        // Define a deterministic toString() for the mocked FormatInfo
        when(formatInfo.toString()).thenReturn("FI");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock after each test
        reset(formatInfo);
    }

    // -----------------------------------------------------------------------
    private SimpleKeywordNode createSpyNode() {
        SimpleKeywordNode node = new SimpleKeywordNode(VALUE);
        node.setFormatInfo(formatInfo);
        SimpleKeywordNode spyNode = spy(node);
        // Stub the protected printNext() method defined in FormattingNode
        doReturn(NEXT_STRING).when(spyNode).printNext();
        return spyNode;
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> optionListProvider() {
        return Stream.of(// empty list
        Arguments.of(Collections.emptyList(), "KeyWord(" + VALUE + ", " + "FI" + ",[])" + NEXT_STRING), // single element
        Arguments.of(Collections.singletonList("optA"), "KeyWord(" + VALUE + ", " + "FI" + ",[optA])" + NEXT_STRING), // multiple elements
        Arguments.of(Arrays.asList("opt1", "opt2", "opt3"), "KeyWord(" + VALUE + ", " + "FI" + ",[opt1, opt2, opt3])" + NEXT_STRING));
    }

    @Test
    void toString_withoutOptions_returnsExpectedString() {
        // GIVEN
        SimpleKeywordNode node = new SimpleKeywordNode(VALUE);
        // the FormattingNode (super‑class) exposes a setter for the formatInfo
        node.setFormatInfo(formatInfo);
        // Spy the node so we can stub the protected printNext() method
        SimpleKeywordNode spyNode = spy(node);
        doReturn(NEXT_STRING).when(spyNode).printNext();
        // WHEN
        String result = spyNode.toString();
        // THEN
        // Expected: "KeyWord(value,FI)" + NEXT_STRING
        String expected = "KeyWord(" + VALUE + "," + formatInfo.toString() + ")" + NEXT_STRING;
        assertEquals(expected, result);
    }

    @Test
    void toString_withOptions_returnsExpectedString() {
        // GIVEN
        SimpleKeywordNode node = new SimpleKeywordNode(VALUE);
        node.setFormatInfo(formatInfo);
        List<String> options = Arrays.asList("opt1", "opt2");
        node.setOptions(options);
        SimpleKeywordNode spyNode = spy(node);
        doReturn(NEXT_STRING).when(spyNode).printNext();
        // WHEN
        String result = spyNode.toString();
        // THEN
        // Expected: "KeyWord(value, FI,[opt1, opt2])" + NEXT_STRING
        // Note the space after the first comma is part of the implementation.
        String expected = "KeyWord(" + VALUE + ", " + formatInfo.toString() + "," + options + ")" + NEXT_STRING;
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------------
    @Test
    void toString_whenFormatInfoIsNull_printsNullLiteral() {
        // GIVEN
        SimpleKeywordNode node = new SimpleKeywordNode(VALUE);
        // deliberately do NOT set formatInfo (remains null)
        SimpleKeywordNode spyNode = spy(node);
        doReturn(NEXT_STRING).when(spyNode).printNext();
        // WHEN
        String result = spyNode.toString();
        // THEN
        // Expected: "KeyWord(value,null)NEXT"
        String expected = "KeyWord(" + VALUE + ",null)" + NEXT_STRING;
        assertEquals(expected, result, "When formatInfo is null, its string representation should be the literal \"null\"");
        verify(spyNode, times(1)).printNext();
    }
}
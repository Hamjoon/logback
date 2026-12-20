package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.pattern.FormatInfo;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_toString_Test {

    private SimpleKeywordNode node;

    private static final String VALUE = "VAL";

    private static final String DEFAULT_VALUE = "default";

    /**
     * Parameter holder for each test case.
     */
    private static class TestCase {

        final String value;

        // may be String, null or a mock
        final Object formatInfo;

        // null means leave as null, empty list allowed
        final List<String> optionList;

        // null, String, or RuntimeException sentinel
        final Object nextNode;

        // expected output when no exception
        final String expected;

        // true when a RuntimeException should be thrown
        final boolean expectException;

        final String description;

        TestCase(String value, Object formatInfo, List<String> optionList, Object nextNode, String expected, boolean expectException, String description) {
            this.value = value;
            this.formatInfo = formatInfo;
            this.optionList = optionList;
            this.nextNode = nextNode;
            this.expected = expected;
            this.expectException = expectException;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so we can control printNext().
        node = spy(new SimpleKeywordNode(VALUE));
        // Stub printNext() to return a deterministic suffix.
        doReturn("NEXT").when(node).printNext();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid side‑effects between tests.
        Mockito.reset(node);
    }

    /**
     * Helper to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getSuperclass().getDeclaredField(// Node -> value, FormattingNode -> formatInfo
            fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field may be declared in the direct superclass
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a fresh spied {@link SimpleKeywordNode} with default constructor arguments.
     */
    private SimpleKeywordNode createSpiedNode() {
        SimpleKeywordNode node = new SimpleKeywordNode(DEFAULT_VALUE);
        return spy(node);
    }

    /**
     * Supplies all test cases defined in the JSON input.
     */
    private static Stream<Arguments> testCasesProvider() {
        List<Arguments> args = new ArrayList<>();
        // group: optionList is null
        args.add(Arguments.of(new TestCase("myKeyword", "fmt", null, null, "KeyWord(myKeyword,fmt)", false, "optionList is null and there is no next node")));
        args.add(Arguments.of(new TestCase("myKeyword", "fmt", null, "DummyNext", "KeyWord(myKeyword,fmt)DummyNext", false, "optionList is null but a next node is present")));
        // group: optionList non-null
        args.add(Arguments.of(new TestCase("kw", "fmt", Collections.singletonList("opt1"), null, "KeyWord(kw, fmt,[opt1])", false, "optionList contains a single element; no next node")));
        args.add(Arguments.of(new TestCase("kw", "fmt", Arrays.asList("a", "b"), "DummyNext", "KeyWord(kw, fmt,[a, b])DummyNext", false, "optionList contains multiple elements and a next node is present")));
        // group: optionList empty
        args.add(Arguments.of(new TestCase("kw", "fmt", Collections.emptyList(), null, "KeyWord(kw, fmt,[])", false, "optionList is an empty list")));
        // group: formatInfo null
        args.add(Arguments.of(new TestCase("kw", null, null, null, "KeyWord(kw,null)", false, "formatInfo is null while optionList is also null")));
        // group: value null
        args.add(Arguments.of(new TestCase(null, "fmt", null, null, "KeyWord(null,fmt)", false, "value is null and optionList is null")));
        // group: empty strings
        args.add(Arguments.of(new TestCase("", "", null, null, "KeyWord(,)", false, "Both value and formatInfo are empty strings")));
        // group: optionList with null element
        args.add(Arguments.of(new TestCase("kw", "fmt", Collections.singletonList(null), null, "KeyWord(kw, fmt,[null])", false, "optionList contains a single null element")));
        // group: optionList toString exception
        args.add(Arguments.of(new TestCase(// optionList will be replaced with a throwing mock later
        "kw", // optionList will be replaced with a throwing mock later
        "fmt", // optionList will be replaced with a throwing mock later
        null, // optionList will be replaced with a throwing mock later
        null, null, true, "optionList toString throws RuntimeException")));
        // group: next node exception
        args.add(Arguments.of(new TestCase(// nextNode will be replaced with a throwing stub later
        "kw", // nextNode will be replaced with a throwing stub later
        "fmt", // nextNode will be replaced with a throwing stub later
        null, // nextNode will be replaced with a throwing stub later
        null, null, true, "next node printNext throws RuntimeException")));
        return args.stream();
    }

    @Test
    void toString_withoutOptions_returnsExpectedString() {
        // optionList is null by default.
        String result = node.toString();
        // Expected format: KeyWord(<value>,<formatInfo>)<printNext>
        // formatInfo is inherited from FormattingNode and is null in this simple setup.
        String expected = "KeyWord(" + VALUE + ",null)NEXT";
        assertEquals(expected, result, "toString() should correctly format when optionList is null");
    }

    @Test
    void toString_withOptions_returnsExpectedString() {
        // Prepare a non‑empty option list.
        List<String> options = Arrays.asList("opt1", "opt2");
        node.setOptions(options);
        String result = node.toString();
        // Expected format when options are present:
        // KeyWord(<value>, <formatInfo>,<optionList>)<printNext>
        // Note the exact placement of spaces/comma as defined in the source.
        String expected = "KeyWord(" + VALUE + ", null," + options + ")NEXT";
        assertEquals(expected, result, "toString() should correctly include the option list when it is not null");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("testCasesProvider")
    void toString_variousScenarios(TestCase tc) throws Exception {
        SimpleKeywordNode node = createSpiedNode();
        // ---- set 'value' field (may be null) ----
        setField(node, "value", tc.value);
        // ---- set 'formatInfo' field ----
        if (tc.formatInfo != null) {
            // create a mock FormatInfo whose toString returns the supplied string
            FormatInfo fmtMock = mock(FormatInfo.class);
            when(fmtMock.toString()).thenReturn(tc.formatInfo.toString());
            setField(node, "formatInfo", fmtMock);
        } else {
            setField(node, "formatInfo", null);
        }
        // ---- set optionList ----
        if (tc.optionList != null) {
            node.setOptions(tc.optionList);
        } else {
            // keep it null (default)
        }
        // ---- special handling for exception‑producing cases ----
        if (tc.expectException) {
            if ("optionList toString throws RuntimeException".equals(tc.description)) {
                // mock a List whose toString throws
                @SuppressWarnings("unchecked")
                List<String> throwingList = mock(List.class);
                when(throwingList.toString()).thenThrow(new RuntimeException("list toString failure"));
                node.setOptions(throwingList);
            } else if ("next node printNext throws RuntimeException".equals(tc.description)) {
                // make printNext throw
                doThrow(new RuntimeException("printNext failure")).when(node).printNext();
            }
        } else {
            // normal stub for printNext()
            String next = (tc.nextNode instanceof String) ? (String) tc.nextNode : "";
            doReturn(next).when(node).printNext();
        }
        // ---- execute and verify ----
        if (tc.expectException) {
            assertThrows(RuntimeException.class, node::toString, "Expected RuntimeException for case: " + tc.description);
        } else {
            String actual = node.toString();
            assertEquals(tc.expected, actual, "Unexpected toString() result for case: " + tc.description);
        }
    }
}
package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FormattingNode_setFormatInfo_Test {

    private FormattingNode formattingNode;

    /**
     * Data holder for a single test case.
     */
    private static class TestCase {

        final FormatInfo input;

        final java.util.function.Consumer<FormattingNode> verifier;

        final String description;

        TestCase(FormatInfo input, java.util.function.Consumer<FormattingNode> verifier, String description) {
            this.input = input;
            this.verifier = verifier;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of FormattingNode expects an int type; the concrete value is irrelevant for the setter tests.
        formattingNode = new FormattingNode(0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        formattingNode = null;
    }

    /**
     * Provides cases for simple non‑null, null and idempotent assignments.
     */
//     private static Stream<TestCase> basicCases() {
//         return Stream.of(new TestCase(new FormatInfo(1, 5, false, false), node -> assertSame(node.getFormatInfo(), node.getFormatInfo(), "Non‑null FormatInfo should be stored unchanged"), "Verify that a non‑null FormatInfo object is stored correctly by the setter."), new TestCase(null, node -> assertNull(node.getFormatInfo(), "Setter should accept null and the internal field becomes null."), "Ensure that the setter accepts null and the internal field becomes null."), new TestCase(new FormatInfo(0, 0, true, false), node -> {
//             FormatInfo fi = node.getFormatInfo();
//             // set the same instance again – the reference must stay the same
//             node.setFormatInfo(fi);
//             assertSame(fi, node.getFormatInfo(), "Setting the same instance twice must keep the same reference");
//         }, "Set the same FormatInfo instance twice and verify that the field still references that instance."), new TestCase(new FormatInfo(10, 20, true, false), node -> {
//             FormatInfo fi = node.getFormatInfo();
//             // Verify the contents via public getters
//             assertEquals(10, fi.getMinLength(), "minLength should be preserved");
//             assertEquals(20, fi.getMaxLength(), "maxLength should be preserved");
//             assertTrue(fi.isLeftPad(), "leftPad flag should be preserved");
//         }, "Confirm that the setter does not alter the contents of the FormatInfo object."));
//     }

    /**
     * Helper that reads an {@code int} field from {@link FormatInfo} via reflection.
     */
//     private static int getIntField(FormatInfo fi, String fieldName) {
//         try {
//             Field f = FormatInfo.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.getInt(fi);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException(e);
//         }
//     }

    @Test
    void setFormatInfo_assignsProvidedInstance() {
        // given
        FormatInfo fi = new FormatInfo(5, 10, true, false);
        // when
        formattingNode.setFormatInfo(fi);
        // then
        assertSame(fi, formattingNode.getFormatInfo(), "The FormattingNode should retain the exact FormatInfo instance passed to setFormatInfo");
    }

    @Test
    void setFormatInfo_allowsNullValue() {
        // given
        // set a non‑null first
        formattingNode.setFormatInfo(new FormatInfo(1, 2));
        // when
        formattingNode.setFormatInfo(null);
        // then
        assertNull(formattingNode.getFormatInfo(), "Setting a null FormatInfo should result in a null value inside FormattingNode");
    }

    @Test
    void setFormatInfo_canBeCalledMultipleTimes() {
        // given
        FormatInfo first = new FormatInfo(1, 3);
        FormatInfo second = new FormatInfo(4, 6, false, true);
        // when
        formattingNode.setFormatInfo(first);
        assertSame(first, formattingNode.getFormatInfo(), "First assignment should be stored correctly");
        formattingNode.setFormatInfo(second);
        // then
        assertSame(second, formattingNode.getFormatInfo(), "Second assignment should replace the previous FormatInfo");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicCases")
    void setFormatInfo_basicScenarios(TestCase tc) {
        // when
        formattingNode.setFormatInfo(tc.input);
        // then
        tc.verifier.accept(formattingNode);
    }

    /**
     * Test that the setter stores the reference, not a copy.
     */
    @Test
    void setFormatInfo_referenceSemantics() throws Exception {
        // given – a mutable FormatInfo
        FormatInfo original = new FormatInfo(3, 7, false, false);
        formattingNode.setFormatInfo(original);
        // then – the node should hold the exact same instance
        assertSame(original, formattingNode.getFormatInfo(), "FormattingNode must keep the same reference that was supplied");
    }

    /**
     * Test replacement of an existing FormatInfo with a new instance.
     */
    @Test
    void setFormatInfo_replaceExistingInstance() {
        // given
        FormatInfo first = new FormatInfo(2, 4, true, false);
        FormatInfo second = new FormatInfo(8, 12, false, false);
        formattingNode.setFormatInfo(first);
        assertSame(first, formattingNode.getFormatInfo(), "Pre‑condition: first instance should be stored");
        // when
        formattingNode.setFormatInfo(second);
        // then
        assertSame(second, formattingNode.getFormatInfo(), "Second instance should replace the first one");
    }

    /**
     * Extreme numeric values (Integer.MAX_VALUE / MIN_VALUE).
     */
//     @Test
//     void setFormatInfo_extremeNumericValues() {
//         // MAX_VALUE case
//         FormatInfo maxInfo = new FormatInfo(Integer.MAX_VALUE, Integer.MAX_VALUE, true, false);
//         formattingNode.setFormatInfo(maxInfo);
//         FormatInfo retrievedMax = formattingNode.getFormatInfo();
//         assertEquals(Integer.MAX_VALUE, retrievedMax.getMinLength(), "max minLength should be stored unchanged");
//         assertEquals(Integer.MAX_VALUE, retrievedMax.getMaxLength(), "max maxLength should be stored unchanged");
//         assertTrue(retrievedMax.isLeftPad(), "max leftPad flag should be stored unchanged");
//         // MIN_VALUE case (negative extremes)
//         FormatInfo minInfo = new FormatInfo(Integer.MIN_VALUE, Integer.MIN_VALUE, false, false);
//         formattingNode.setFormatInfo(minInfo);
//         FormatInfo retrievedMin = formattingNode.getFormatInfo();
//         assertEquals(Integer.MIN_VALUE, retrievedMin.getMinLength(), "min minLength should be stored unchanged");
//         assertEquals(Integer.MIN_VALUE, retrievedMin.getMaxLength(), "min maxLength should be stored unchanged");
//         assertFalse(retrievedMin.isLeftPad(), "min leftPad flag should be stored unchanged");
//     }

    /**
     * Null handling sequence – calling setFormatInfo(null) repeatedly.
     */
    @Test
    void setFormatInfo_nullHandlingSequence() {
        // first null
        formattingNode.setFormatInfo(null);
        assertNull(formattingNode.getFormatInfo(), "After first null call, value should be null");
        // second null – still null
        formattingNode.setFormatInfo(null);
        assertNull(formattingNode.getFormatInfo(), "After second null call, value should remain null");
    }

    /**
     * Mixed sequence: non‑null then null.
     */
    @Test
    void setFormatInfo_nonNullThenNullSequence() {
        // set a non‑null instance first
        FormatInfo fi = new FormatInfo(5, 5, true, false);
        formattingNode.setFormatInfo(fi);
        assertSame(fi, formattingNode.getFormatInfo(), "Non‑null instance should be stored before null replacement");
        // now set null
        formattingNode.setFormatInfo(null);
        assertNull(formattingNode.getFormatInfo(), "After setting null, the stored reference should be cleared");
    }
}
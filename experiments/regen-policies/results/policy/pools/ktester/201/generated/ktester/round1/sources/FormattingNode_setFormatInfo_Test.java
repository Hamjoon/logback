package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingNode_setFormatInfo_Test {

    private FormattingNode formattingNode;

    @BeforeEach
    void setupBeforeEach() {
        // Use the simplest constructor – the concrete type of the node is not
        // relevant for the setter/getter behaviour.
        formattingNode = new FormattingNode(Node.LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        formattingNode = null;
    }

    /**
     * Group: setFormatInfo with extreme integer boundaries
     */
    static Stream<FormatInfo> extremeBoundaryProvider() {
        FormatInfo maxInfo = new FormatInfo(Integer.MAX_VALUE, Integer.MAX_VALUE);
        // mimic the original intent
        maxInfo.setLeftPad(true);
        FormatInfo minInfo = new FormatInfo(Integer.MIN_VALUE, Integer.MIN_VALUE);
        minInfo.setLeftPad(false);
        return Stream.of(maxInfo, minInfo);
    }

    @Test
    void setFormatInfo_assigns_given_instance() {
        // given
        FormatInfo formatInfo = new FormatInfo(5, 10, true, false);
        // when
        formattingNode.setFormatInfo(formatInfo);
        // then
        assertSame(formatInfo, formattingNode.getFormatInfo(), "The formatInfo set via setFormatInfo should be returned by getFormatInfo");
    }

    @Test
    void setFormatInfo_allows_null_value() {
        // given
        // set a non‑null first
        formattingNode.setFormatInfo(new FormatInfo(1, 2));
        // when
        formattingNode.setFormatInfo(null);
        // then
        assertNull(formattingNode.getFormatInfo(), "Setting a null FormatInfo should result in a null value being returned");
    }

    @Test
    void setFormatInfo_multiple_calls_override_previous_value() {
        // given
        FormatInfo first = new FormatInfo(1, 3);
        FormatInfo second = new FormatInfo(4, 8, false, true);
        // when
        formattingNode.setFormatInfo(first);
        formattingNode.setFormatInfo(second);
        // then
        assertSame(second, formattingNode.getFormatInfo(), "The most recent FormatInfo should replace the previous one");
    }

    /**
     * Group: setFormatInfo with a non‑null FormatInfo
     */
    @Test
    void setFormatInfo_withRegularFormatInfo_returnsSameInstance() {
        // given
        FormatInfo formatInfo = new FormatInfo(5, 10);
        // when
        formattingNode.setFormatInfo(formatInfo);
        // then
        assertSame(formatInfo, formattingNode.getFormatInfo(), "Assign a regular FormatInfo object and verify that the node stores exactly that instance.");
    }

    /**
     * Group: setFormatInfo with null (clearing the value)
     */
    @Test
    void setFormatInfo_withNull_clearsPreviouslyStoredValue() {
        // given
        formattingNode.setFormatInfo(new FormatInfo(2, 4));
        // when
        formattingNode.setFormatInfo(null);
        // then
        assertNull(formattingNode.getFormatInfo(), "Passing null should clear any previously stored formatInfo.");
    }

    /**
     * Group: setFormatInfo called twice – second call overrides first
     */
    @Test
    void setFormatInfo_twice_secondOverridesFirst() {
        // given
        FormatInfo first = new FormatInfo(1, 2);
        first.setLeftPad(true);
        FormatInfo second = new FormatInfo(3, 4);
        second.setLeftPad(false);
        // when
        formattingNode.setFormatInfo(first);
        formattingNode.setFormatInfo(second);
        // then
        assertSame(second, formattingNode.getFormatInfo(), "After the second call, FormattingNode.getFormatInfo() should return the secondFormatInfo instance");
    }

    @ParameterizedTest
    @MethodSource("extremeBoundaryProvider")
    void setFormatInfo_extremeBoundaries_areStoredUnchanged(FormatInfo extremeInfo) {
        // when
        formattingNode.setFormatInfo(extremeInfo);
        // then
        assertSame(extremeInfo, formattingNode.getFormatInfo(), "FormattingNode should store the same FormatInfo instance even when it contains extreme integer values.");
    }

    /**
     * Group: setFormatInfo with mutable FormatInfo (reference semantics)
     */
    @Test
    void setFormatInfo_mutableInstance_reflectsSubsequentModifications() {
        // given
        FormatInfo mutableInfo = new FormatInfo(1, 2);
        mutableInfo.setLeftPad(false);
        formattingNode.setFormatInfo(mutableInfo);
        // when – mutate the original instance after it has been set
        mutableInfo.setMin(99);
        mutableInfo.setMax(100);
        mutableInfo.setLeftPad(true);
        // then – the node should expose the mutated state because it kept the reference
        FormatInfo retrieved = formattingNode.getFormatInfo();
        assertNotNull(retrieved, "Retrieved FormatInfo should not be null");
        assertEquals(99, retrieved.getMin(), "Min should reflect the mutation");
        assertEquals(100, retrieved.getMax(), "Max should reflect the mutation");
        assertTrue(retrieved.isLeftPad(), "LeftPad flag should reflect the mutation");
    }

    /**
     * Group: setFormatInfo called twice with the same instance
     */
    @Test
    void setFormatInfo_twiceWithSameInstance_keepsSameReference() {
        // given
        FormatInfo info = new FormatInfo(5, 10);
        // when
        formattingNode.setFormatInfo(info);
        // second call with the identical object
        formattingNode.setFormatInfo(info);
        // then
        assertSame(info, formattingNode.getFormatInfo(), "Calling setFormatInfo repeatedly with the identical object should leave the stored reference unchanged.");
    }

    /**
     * Group: setFormatInfo with a subclass of FormatInfo
     */
    @Test
    void setFormatInfo_withSubclass_preservesRuntimeTypeAndBehaviour() {
        // given – anonymous subclass overriding toString()
        FormatInfo subclassInfo = new FormatInfo(3, 6) {

            {
                setLeftPad(true);
            }

            @Override
            public String toString() {
                return "Custom";
            }
        };
        // when
        formattingNode.setFormatInfo(subclassInfo);
        // then
        FormatInfo retrieved = formattingNode.getFormatInfo();
        assertNotNull(retrieved, "Retrieved FormatInfo should not be null");
        assertTrue(retrieved instanceof FormatInfo, "Retrieved object should be an instance of FormatInfo");
        assertEquals("Custom", retrieved.toString(), "Runtime type and overridden behavior must be preserved.");
    }

    /**
     * Group: setFormatInfo with zero and negative values
     */
    @Test
    void setFormatInfo_zeroValues_areStoredCorrectly() {
        // given
        FormatInfo zeroInfo = new FormatInfo(0, 0);
        // when
        formattingNode.setFormatInfo(zeroInfo);
        // then
        FormatInfo retrieved = formattingNode.getFormatInfo();
        assertEquals(0, retrieved.getMin(), "Zero min should be stored correctly");
        assertEquals(0, retrieved.getMax(), "Zero max should be stored correctly");
    }

    @Test
    void setFormatInfo_negativeValues_areStoredCorrectly() {
        // given
        FormatInfo negativeInfo = new FormatInfo(-5, -1);
        negativeInfo.setLeftPad(true);
        // when
        formattingNode.setFormatInfo(negativeInfo);
        // then
        FormatInfo retrieved = formattingNode.getFormatInfo();
        assertEquals(-5, retrieved.getMin(), "Negative min should be stored correctly");
        assertEquals(-1, retrieved.getMax(), "Negative max should be stored correctly");
        assertTrue(retrieved.isLeftPad(), "LeftPad flag should be stored correctly for negative values");
    }
}

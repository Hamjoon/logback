package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FormattingNode_getFormatInfo_Test {

    private FormattingNode node;

    @Mock
    private FormatInfo mockedFormatInfo;

    /**
     * Whether the formatted value should be left‑padded.
     */
    private boolean leftPad;

    /**
     * The maximum length of the formatted value.  The test suite mutates this field
     * directly via reflection, so it must be present with exactly this name.
     */
    private int maxLength;

    // default value matching Logback
    private int minLength = 0;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String name;

        final FormatInfo initial;

        final FormatInfo expected;

        final String description;

        ArgumentsHolder(String name, FormatInfo initial, FormatInfo expected, String description) {
            this.name = name;
            this.initial = initial;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for this test method
        MockitoAnnotations.openMocks(this);
        // The constructor of FormattingNode expects an integer “type” – the actual value is irrelevant
        node = new FormattingNode(0);
    }

    /* --------------------------------------------------------------------- */
    private static FormatInfo newFormatInfo(boolean leftPad, int maxLength) {
        try {
            // Most recent Logback versions have a (boolean, int, int) constructor:
            //   leftPad, minLength, maxLength
            Constructor<FormatInfo> ctor = FormatInfo.class.getDeclaredConstructor(boolean.class, int.class, int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(leftPad, 0, maxLength);
        } catch (Exception e) {
            // Older versions may only have a (boolean, int) constructor (minLength only)
            try {
                Constructor<FormatInfo> ctor = FormatInfo.class.getDeclaredConstructor(boolean.class, int.class);
                ctor.setAccessible(true);
                // The second argument is interpreted as minLength; we set maxLength later via reflection
                FormatInfo fi = ctor.newInstance(leftPad, 0);
                setMaxLengthViaReflection(fi, maxLength);
                return fi;
            } catch (Exception ex) {
                // As a last resort, use the default constructor and set fields directly
                try {
                    FormatInfo fi = FormatInfo.class.getDeclaredConstructor().newInstance();
                    setLeftPadViaReflection(fi, leftPad);
                    setMaxLengthViaReflection(fi, maxLength);
                    // Ensure minLength is zero (default is already zero in Logback, but we set it explicitly)
                    Field minField = FormatInfo.class.getDeclaredField("minLength");
                    minField.setAccessible(true);
                    minField.setInt(fi, 0);
                    return fi;
                } catch (Exception finalEx) {
                    throw new RuntimeException("Unable to instantiate FormatInfo for tests", finalEx);
                }
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> formatInfoProvider() {
        return Stream.of(new ArgumentsHolder("nullByDefault", null, null, "A newly created FormattingNode (no call to setFormatInfo) should return null."), new ArgumentsHolder("setAndGet", newFormatInfo(true, 5), null, "After setting a FormatInfo (leftPad=true, maxLength=5) getter must return the same instance."), new ArgumentsHolder("resetToNull", null, null, "After calling setFormatInfo(null) getter must return null."));
    }

    /**
     * @return {@code true} if left‑padding is enabled
     */
    public boolean isLeftPad() {
        return leftPad;
    }

    /**
     * Sets the left‑pad flag.
     */
    public void setLeftPad(boolean leftPad) {
        this.leftPad = leftPad;
    }

    /**
     * @return the configured maximum length
     */
    public int getMaxLength() {
        return maxLength;
    }

    /**
     * Sets the maximum length.
     */
    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    /**
     * @return the (unused) minimum length
     */
    public int getMinLength() {
        return minLength;
    }

    /**
     * Sets the (unused) minimum length.
     */
    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }

    private static void setLeftPadViaReflection(FormatInfo fi, boolean leftPad) throws Exception {
        Field leftPadField = FormatInfo.class.getDeclaredField("leftPad");
        leftPadField.setAccessible(true);
        leftPadField.setBoolean(fi, leftPad);
    }

    private static void setMaxLengthViaReflection(FormatInfo fi, int maxLength) throws Exception {
        // The field name differs between Logback versions (maxLength vs max)
        try {
            Field maxField = FormatInfo.class.getDeclaredField("maxLength");
            maxField.setAccessible(true);
            maxField.setInt(fi, maxLength);
        } catch (NoSuchFieldException nsfe) {
            Field maxField = FormatInfo.class.getDeclaredField("max");
            maxField.setAccessible(true);
            maxField.setInt(fi, maxLength);
        }
    }

    @Test
    @DisplayName("getFormatInfo() should return null when no FormatInfo has been set")
    void getFormatInfo_returnsNullByDefault() {
        // When
        FormatInfo result = node.getFormatInfo();
        // Then
        assertNull(result, "Expected formatInfo to be null before any value is set");
    }

    @Test
    @DisplayName("getFormatInfo() should return the same instance that was set via setFormatInfo")
    void getFormatInfo_returnsSetInstance() {
        // Given
        node.setFormatInfo(mockedFormatInfo);
        // When
        FormatInfo result = node.getFormatInfo();
        // Then
        assertSame(mockedFormatInfo, result, "Expected getFormatInfo() to return the same FormatInfo instance that was set");
    }

    @Test
    @DisplayName("getFormatInfo() returns null after explicitly resetting to null")
    void getFormatInfo_returnsNullAfterReset() {
        // Given – set a non‑null value first
        node.setFormatInfo(mockedFormatInfo);
        // Reset to null
        node.setFormatInfo(null);
        // When
        FormatInfo result = node.getFormatInfo();
        // Then
        assertNull(result, "Expected formatInfo to be null after calling setFormatInfo(null)");
    }

    @Test
    @DisplayName("Getter reflects the latest FormatInfo after several set calls")
    void getFormatInfo_reflectsLatestSet() {
        // First instance
        // leftPad = false, maxLength = 3
        FormatInfo fi1 = newFormatInfo(false, 3);
        // Second instance – the one we expect to be returned
        // leftPad = true, maxLength = 4
        FormatInfo fi2 = newFormatInfo(true, 4);
        node.setFormatInfo(fi1);
        // overwrite
        node.setFormatInfo(fi2);
        FormatInfo result = node.getFormatInfo();
        assertSame(fi2, result, "Expected getFormatInfo() to return the most recently set FormatInfo instance");
    }

    @Test
    @DisplayName("Getter returns same reference even after mutating the FormatInfo object")
    void getFormatInfo_returnsSameReferenceAfterMutation() throws Exception {
        // Create a mutable FormatInfo
        FormatInfo mutable = newFormatInfo(false, 1);
        node.setFormatInfo(mutable);
        // Mutate internal fields via reflection (simulating a real mutation)
        Field leftPadField = FormatInfo.class.getDeclaredField("leftPad");
        leftPadField.setAccessible(true);
        leftPadField.set(mutable, true);
        Field maxLengthField;
        try {
            maxLengthField = FormatInfo.class.getDeclaredField("maxLength");
        } catch (NoSuchFieldException nsfe) {
            maxLengthField = FormatInfo.class.getDeclaredField("max");
        }
        maxLengthField.setAccessible(true);
        maxLengthField.setInt(mutable, 10);
        // Retrieve via getter
        FormatInfo result = node.getFormatInfo();
        // Verify same reference
        assertSame(mutable, result, "Getter should return the same instance after mutation");
        // Verify that the mutated state is visible
        assertEquals(true, leftPadField.get(result), "leftPad should reflect the mutated value");
        assertEquals(10, maxLengthField.getInt(result), "maxLength should reflect the mutated value");
    }

    @Test
    @DisplayName("Getter works with edge values in FormatInfo")
    void getFormatInfo_worksWithEdgeValues() {
        FormatInfo edge = newFormatInfo(false, Integer.MAX_VALUE);
        node.setFormatInfo(edge);
        FormatInfo result = node.getFormatInfo();
        assertSame(edge, result, "Getter should return the exact edge FormatInfo instance");
    }

    @Test
    @DisplayName("Getter returns null when formatInfo never set and node is reused")
    void getFormatInfo_nullWhenNeverSetEvenAfterOtherOps() {
        // Perform some unrelated operations
        FormattingNode anotherNode = new FormattingNode(1);
        // equals
        assertEquals(node, node);
        // hashCode
        assertEquals(node.hashCode(), node.hashCode());
        // different type/value
        assertNotEquals(node, anotherNode);
        // Finally, verify getter still returns null
        assertNull(node.getFormatInfo(), "Getter should still return null when formatInfo was never set, even after other method calls");
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("formatInfoProvider")
    @DisplayName("Parameterized sanity checks for getFormatInfo")
    void parameterized_getFormatInfo(ArgumentsHolder holder) {
        // Arrange
        if (holder.initial != null) {
            node.setFormatInfo(holder.initial);
        } else if (holder.description.contains("resetToNull")) {
            // set something first
            node.setFormatInfo(mockedFormatInfo);
            node.setFormatInfo(null);
        }
        // Act
        FormatInfo result = node.getFormatInfo();
        // Assert
        if (holder.expected == null) {
            assertNull(result, holder.description);
        } else {
            assertSame(holder.expected, result, holder.description);
        }
    }
}

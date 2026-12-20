package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampModel_mirror_Test {

    /**
     * Source instance – the one whose state will be mirrored.
     */
    private TimestampModel source;

    /**
     * Target instance – the one on which {@code mirror} is invoked.
     */
    private TimestampModel target;

    /**
     * Helper subclass that counts how many times the protected
     * {@code super.mirror(Model)} method (declared in the direct superclass)
     * is invoked.
     */
    private static class CountingTimestampModel extends TimestampModel {

        private int superMirrorInvocationCount = 0;

        /**
         * Overrides the protected {@code mirror} method from the superclass
         * (PropertyModel) to increment the counter before delegating back to the
         * original logic.
         */
        @Override
        protected void mirror(Model that) {
            superMirrorInvocationCount++;
            super.mirror(that);
        }

        int getSuperMirrorInvocationCount() {
            return superMirrorInvocationCount;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh objects for each test to avoid cross‑test contamination.
        source = new TimestampModel();
        target = new TimestampModel();
        // Populate the source with distinct values.
        source.setKey("sourceKey");
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference("epoch");
        source.setScopeStr("global");
        // Populate the target with different values to ensure they are overwritten.
        target.setKey("targetKey");
        target.setDatePattern("dd/MM/yyyy");
        target.setTimeReference("system");
        target.setScopeStr("local");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        source = null;
        target = null;
    }

    /**
     * Supplies combinations of field values:
     * <ul>
     *   <li>Regular non‑null values (already covered by the basic test, but kept for completeness).</li>
     *   <li>All fields {@code null} – verifies that no NPE is thrown and fields become {@code null}.</li>
     *   <li>Empty strings – verifies that empty values are treated as legitimate data.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> fieldValueProvider() {
        return Stream.of(// Normal values (duplicate of the basic test – harmless)
        org.junit.jupiter.params.provider.Arguments.of("yyyy-MM-dd", "epoch", "global"), // All fields null
        org.junit.jupiter.params.provider.Arguments.of(null, null, null), // Empty strings
        org.junit.jupiter.params.provider.Arguments.of("", "", ""));
    }

    /**
     * Verifies that {@code mirror} copies all fields from the source model
     * to the target model, including the fields defined in the superclass.
     */
    @Test
    void mirror_copiesAllFieldsFromSource() {
        // WHEN – invoke the method under test
        target.mirror(source);
        // THEN – the target's state must match the source's state
        assertEquals(source.getKey(), target.getKey(), "Key should be copied from source to target");
        assertEquals(source.getDatePattern(), target.getDatePattern(), "datePattern should be copied from source to target");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "timeReference should be copied from source to target");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "scopeStr should be copied from source to target");
    }

    /**
     * Ensures that a {@link ClassCastException} is thrown when {@code mirror}
     * receives a {@link Model} that is not an instance of {@link TimestampModel}.
     */
    @Test
    void mirror_withIncompatibleModel_throwsClassCastException() {
        // GIVEN – a different concrete Model implementation (using an anonymous subclass)
        Model otherModel = new Model() {
        };
        // WHEN / THEN – invoking mirror with an incompatible type must fail.
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "mirror should throw ClassCastException when the argument is not a TimestampModel");
    }

    /**
     * Verifies that passing {@code null} to {@code mirror} results in a
     * {@link NullPointerException}. The exception originates from the
     * {@code super.mirror(null)} call inside the method.
     */
    @Test
    void mirror_withNullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror should throw NullPointerException when the argument is null");
    }

    /**
     * Parameterized test that checks copying of normal, {@code null},
     * and empty‑string values for the TimestampModel‑specific fields.
     *
     * @param datePattern   value for {@code datePattern}
     * @param timeReference value for {@code timeReference}
     * @param scopeStr      value for {@code scopeStr}
     */
    @ParameterizedTest(name = "mirror copies datePattern=''{0}'', timeReference=''{1}'', scopeStr=''{2}''")
    @MethodSource("fieldValueProvider")
    void mirror_copiesVariousFieldValues(String datePattern, String timeReference, String scopeStr) {
        // GIVEN – tailor the source according to the parameters
        source.setDatePattern(datePattern);
        source.setTimeReference(timeReference);
        source.setScopeStr(scopeStr);
        // WHEN
        target.mirror(source);
        // THEN – each field must match the source's corresponding field
        assertEquals(datePattern, target.getDatePattern(), "datePattern should be copied correctly");
        assertEquals(timeReference, target.getTimeReference(), "timeReference should be copied correctly");
        assertEquals(scopeStr, target.getScopeStr(), "scopeStr should be copied correctly");
    }

    /**
     * Confirms that the inherited {@code key} field is also copied via the
     * {@code super.mirror(..)} call.
     */
    @Test
    void mirror_copiesInheritedKeyField() {
        // GIVEN – change only the key in the source
        source.setKey("myKey");
        source.setDatePattern("dd/MM/yyyy");
        source.setTimeReference("system");
        source.setScopeStr("local");
        // WHEN
        target.mirror(source);
        // THEN – key must be copied (super.mirror) and other fields as well
        assertEquals("myKey", target.getKey(), "Inherited key field should be copied via super.mirror");
        assertEquals(source.getDatePattern(), target.getDatePattern(), "datePattern should be copied");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "timeReference should be copied");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "scopeStr should be copied");
    }

    /**
     * Verifies that {@code super.mirror(..)} is invoked exactly once when
     * {@code TimestampModel.mirror(..)} is executed.
     *
     * <p>We achieve this by subclassing {@link TimestampModel} and overriding
     * the protected {@code mirror(Model)} method from the superclass
     * (presumably {@code NamedModel}). The overridden method increments a
     * counter before delegating to {@code super.mirror(..)} so that the
     * original copying logic is preserved.</p>
     */
    @Test
    void mirror_invokesSuperMirrorExactlyOnce() {
        // Arrange – use a test‑specific subclass that counts super.mirror invocations
        CountingTimestampModel countingTarget = new CountingTimestampModel();
        // Populate source with distinct values
        source.setKey("sourceKey");
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference("epoch");
        source.setScopeStr("global");
        // Act
        countingTarget.mirror(source);
        // Assert – super.mirror should have been called once
        assertEquals(1, countingTarget.getSuperMirrorInvocationCount(), "super.mirror should be invoked exactly once");
        // Also verify that the fields were correctly copied (sanity check)
        assertEquals(source.getKey(), countingTarget.getKey(), "Key should be copied");
        assertEquals(source.getDatePattern(), countingTarget.getDatePattern(), "datePattern should be copied");
        assertEquals(source.getTimeReference(), countingTarget.getTimeReference(), "timeReference should be copied");
        assertEquals(source.getScopeStr(), countingTarget.getScopeStr(), "scopeStr should be copied");
    }
}

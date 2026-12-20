package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class AppenderRefModel_hashCode_Test extends NamedModel {

    private AppenderRefModel modelA;

    private AppenderRefModel modelB;

    private String ref;

//     @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test
        modelA = new AppenderRefModel();
        modelB = new AppenderRefModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean references
        modelA = null;
        modelB = null;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    /**
     * Verify that two objects that are equal produce the same hash code.
     * The equality contract of {@link AppenderRefModel} (as defined by its
     * {@code equals} implementation) should be consistent with {@code hashCode}.
     */
//     @Test
//     void hashCode_shouldBeEqualForEqualObjects() {
//         // given
//         String ref = "myAppender";
//         modelA.setRef(ref);
//         modelB.setRef(ref);
//         // when
//         boolean areEqual = modelA.equals(modelB);
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // then
//         assertTrue(areEqual, "Objects with the same ref should be equal");
//         assertEquals(hashA, hashB, "Equal objects must have identical hash codes");
//     }

    /**
     * Verify that changing the {@code ref} field changes the hash code.
     * While hash collisions are possible, in normal use a different ref
     * should result in a different hash code because {@code Objects.hash(ref)}
     * is part of the calculation.
     */
//     @Test
//     void hashCode_shouldDifferWhenRefDiffers() {
//         // given
//         modelA.setRef("refOne");
//         modelB.setRef("refTwo");
//         // when
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // then
//         assertNotEquals(hashA, hashB, "Objects with different refs are expected to have different hash codes");
//     }

    /**
     * Verify that the hash code is stable across multiple invocations
     * on the same instance when the state does not change.
     */
//     @Test
//     void hashCode_shouldBeStableAcrossCalls() {
//         // given
//         modelA.setRef("stableRef");
//         // when
//         int first = modelA.hashCode();
//         int second = modelA.hashCode();
//         int third = modelA.hashCode();
//         // then
//         assertEquals(first, second, "Hash code should be consistent across calls");
//         assertEquals(second, third, "Hash code should be consistent across calls");
//     }

    /**
     * Verify that {@code hashCode()} returns a deterministic integer when
     * {@code ref} is {@code null}.  According to the implementation,
     * {@code Objects.hash(null)} yields {@code 0}, so the result must be
     * {@code 31 * super.hashCode()}.
     */
//     @Test
//     void hashCode_withNullRef_returnsSuperHashTimesPrime() throws Exception {
//         // given: a fresh model with the default (null) ref
//         // when
//         int actualHash = modelA.hashCode();
//         // obtain the superclass hash via reflection
//         Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
//         superHashMethod.setAccessible(true);
//         int superHash = (int) superHashMethod.invoke(modelA);
//         // then
//         // Objects.hash(null) == 0
//         int expected = 31 * superHash + Objects.hash((Object) null);
//         assertEquals(expected, actualHash, "hashCode() with null ref should equal 31 * super.hashCode()");
//     }

    /**
     * Verify that modifying {@code ref} on the same instance changes the
     * returned hash code, demonstrating that the method reflects the current
     * state of the object.
     */
//     @Test
//     void hashCode_changesAfterRefModification() {
//         // given
//         modelA.setRef("first");
//         int hashBefore = modelA.hashCode();
//         // when
//         modelA.setRef("second");
//         int hashAfter = modelA.hashCode();
//         // then
//         assertNotEquals(hashBefore, hashAfter, "hashCode should change after the ref field is modified");
//     }

    /**
     * Verify that the hash code incorporates the superclass's hash code.
     * The expected value is {@code (31 * superHash) + Objects.hash(ref)}.
     */
//     @Test
//     void hashCode_incorporatesSuperHashCode() throws Exception {
//         // given
//         modelA.setRef("test");
//         // obtain the superclass hash via reflection
//         Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
//         superHashMethod.setAccessible(true);
//         int superHash = (int) superHashMethod.invoke(modelA);
//         int expected = 31 * superHash + Objects.hash("test");
//         // when
//         int actual = modelA.hashCode();
//         // then
//         assertEquals(expected, actual, "hashCode should combine super.hashCode() with Objects.hash(ref)");
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AppenderRefModel)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        AppenderRefModel that = (AppenderRefModel) o;
        return Objects.equals(this.ref, that.ref);
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hash(ref);
    }

    /**
     * Mirrors the state of another {@link Model} into this instance.
     * The default behaviour of {@link NamedModel} is retained and the
     * {@code ref} field is copied when the source model is an
     * {@link AppenderRefModel}.
     */
    @Override
    protected void mirror(Model other) {
        super.mirror(other);
        if (other instanceof AppenderRefModel) {
            this.ref = ((AppenderRefModel) other).ref;
        }
    }
}
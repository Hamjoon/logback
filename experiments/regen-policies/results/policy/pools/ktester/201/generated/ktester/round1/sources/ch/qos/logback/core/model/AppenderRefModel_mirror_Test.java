package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AppenderRefModel_mirror_Test {

    @Test
    void mirrorCopiesRef() {
        // given
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("myAppender");
        AppenderRefModel target = new AppenderRefModel();
        // when
        target.mirror(source);
        // then
        assertEquals("myAppender", target.getRef(), "mirror should copy the ref value from the source model");
    }

    @Test
    void mirrorHandlesNullRef() {
        // given
        // ref is null by default
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(null);
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("initialValue");
        // when
        target.mirror(source);
        // then
        assertNull(target.getRef(), "mirror should set the ref to null when the source ref is null");
    }

    @Test
    void mirrorWithIncompatibleModelThrowsClassCastException() {
        // given
        AppenderRefModel target = new AppenderRefModel();
        // a plain Model that is NOT an AppenderRefModel
        Model incompatible = mock(Model.class);
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(incompatible), "mirror should throw ClassCastException when passed a Model that is not an AppenderRefModel");
    }

    /**
     * Passing a {@code null} argument to {@code mirror} should result in a
     * {@link NullPointerException}. The cast itself succeeds (null can be cast),
     * but the subsequent call to {@code super.mirror(null)} triggers the NPE.
     */
    @Test
    @DisplayName("mirror throws NPE when argument is null")
    void mirrorWithNullArgumentThrowsNPE() {
        // given
        AppenderRefModel target = new AppenderRefModel();
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror should throw NullPointerException when passed a null argument");
    }

    /**
     * Parameterized test that covers both normal copying and copying of a null
     * reference in a single method. This demonstrates the use of JUnit 5's
     * {@code @ParameterizedTest} feature.
     *
     * @param sourceRef the value set on the source model (can be {@code null})
     * @param expectedRef the expected value on the target after mirroring
     */
    @ParameterizedTest(name = "source ref = \"{0}\", expected target ref = \"{1}\"")
    @CsvSource({ // normal copying
    "'FILE_APPENDER', FILE_APPENDER", // empty string (still a valid value)
    "'', ''", // literal string "null" will be interpreted as null by JUnit
    "'null', null" })
    @DisplayName("parameterized mirror copying")
    void parameterizedMirrorCopiesRef(String sourceRef, String expectedRef) {
        // given
        AppenderRefModel source = new AppenderRefModel();
        // JUnit passes the literal string "null" as a null reference when using CsvSource with the word null
        source.setRef(sourceRef);
        AppenderRefModel target = new AppenderRefModel();
        // when
        target.mirror(source);
        // then
        assertEquals(expectedRef, target.getRef(), () -> "After mirroring, target.ref should be " + expectedRef);
    }
}

package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getFile_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        propertyModel = null;
    }

    static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of("config.xml", "config.xml"), Arguments.of("/var/log/app.log", "/var/log/app.log"), Arguments.of("C:\\temp\\settings.properties", "C:\\temp\\settings.properties"));
    }

    static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("", ""), Arguments.of("   ", "   "));
    }

    static Stream<Arguments> overwriteBehaviorProvider() {
        return Stream.of(Arguments.of("first.xml", "second.xml", "second.xml"), Arguments.of("temp.cfg", null, null));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("config©.xml", "config©.xml"), Arguments.of("line\nbreak.cfg", "line\nbreak.cfg"));
    }

    static Stream<Arguments> relativePathProvider() {
        return Stream.of(Arguments.of("./relative/path.properties", "./relative/path.properties"), Arguments.of("../up/one/level.yml", "../up/one/level.yml"));
    }

    @Test
    @DisplayName("getFile() should return the value set via setFile()")
    void testGetFileReturnsSetValue() {
        // given
        String expectedFile = "config/logback.xml";
        propertyModel.setFile(expectedFile);
        // when
        String actualFile = propertyModel.getFile();
        // then
        assertEquals(expectedFile, actualFile, "getFile() should return the same string that was set with setFile()");
    }

    @Test
    @DisplayName("getFile() should return null when no file has been set")
    void testGetFileReturnsNullWhenNotSet() {
        // given – no call to setFile(), the internal field remains its default (null)
        // when
        String actualFile = propertyModel.getFile();
        // then
        assertNull(actualFile, "getFile() should return null if no file has been assigned");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") → getFile() = \"{1}\"")
    @MethodSource("normalBehaviorProvider")
    @DisplayName("Normal behavior – getter returns the value set via setFile")
    void testNormalBehavior(String fileToSet, String expected) {
        // given
        propertyModel.setFile(fileToSet);
        // when
        String actual = propertyModel.getFile();
        // then
        assertEquals(expected, actual, "getFile() must return exactly the string that was set via setFile()");
    }

    @Test
    @DisplayName("Null handling – getFile() returns null after explicit setFile(null)")
    void testNullHandlingExplicitNull() {
        // given
        propertyModel.setFile(null);
        // when
        String actual = propertyModel.getFile();
        // then
        assertNull(actual, "getFile() must return null after setFile(null)");
    }

    @Test
    @DisplayName("State isolation – changes to other fields do not affect getFile()")
    void testStateIsolation() {
        // given – set all mutable fields
        propertyModel.setFile("app.properties");
        propertyModel.setValue("someValue");
        propertyModel.setResource("classpath:resource");
        propertyModel.setScopeStr("context");
        // when
        String actual = propertyModel.getFile();
        // then
        assertEquals("app.properties", actual, "Only the file field should influence getFile(); other fields must be ignored");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") → getFile() = \"{1}\"")
    @MethodSource("edgeCaseProvider")
    @DisplayName("Edge cases – empty and whitespace strings")
    void testEdgeCases(String fileToSet, String expected) {
        // given
        propertyModel.setFile(fileToSet);
        // when
        String actual = propertyModel.getFile();
        // then
        assertEquals(expected, actual, "Empty or whitespace-only strings must be stored and returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") then setFile(\"{1}\") → getFile() = \"{2}\"")
    @MethodSource("overwriteBehaviorProvider")
    @DisplayName("Overwrite behavior – successive setFile calls")
    void testOverwriteBehavior(String first, String second, String expected) {
        // given – first assignment
        propertyModel.setFile(first);
        // when – second assignment (could be null)
        propertyModel.setFile(second);
        // then
        assertEquals(expected, propertyModel.getFile(), "The most recent setFile() call must determine the value returned by getFile()");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") → getFile() = \"{1}\"")
    @MethodSource("specialCharactersProvider")
    @DisplayName("Special characters – Unicode and control characters")
    void testSpecialCharacters(String fileToSet, String expected) {
        // given
        propertyModel.setFile(fileToSet);
        // when
        String actual = propertyModel.getFile();
        // then
        assertEquals(expected, actual, "Unicode and control characters must be preserved exactly");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") → getFile() = \"{1}\"")
    @MethodSource("relativePathProvider")
    @DisplayName("Relative path handling – dot and double‑dot segments")
    void testRelativePathHandling(String fileToSet, String expected) {
        // given
        propertyModel.setFile(fileToSet);
        // when
        String actual = propertyModel.getFile();
        // then
        assertEquals(expected, actual, "Relative path strings must be stored unchanged; no resolution should occur");
    }
}
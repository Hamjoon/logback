package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportModel_getClassName_Test {

    private ImportModel importModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        importModel = null;
    }

    private static Stream<Arguments> provideClassNameScenarios() {
        return Stream.of(// case: not set → null
        Arguments.of("No className set – should return null", null, null), // case: set via setter → same value
        Arguments.of("className set via setter – should return the same string", "com.example.Foo", "com.example.Foo"));
    }

    @Test
    void getClassName_returnsValueSetViaSetter() {
        // given
        String expected = "com.example.MyClass";
        importModel.setClassName(expected);
        // when
        String actual = importModel.getClassName();
        // then
        assertEquals(expected, actual, "getClassName should return the value set by setClassName");
    }

    @Test
    void getClassName_returnsNullWhenNotSet() {
        // given – importModel is freshly instantiated and className has not been set
        // when
        String actual = importModel.getClassName();
        // then
        assertNull(actual, "getClassName should return null if className has not been set");
    }

    @ParameterizedTest(name = "[{index}] className={0} → expected={1}")
    @MethodSource("provideClassNameScenarios")
    void getClassName_parameterized(String description, String classNameToSet, String expected) {
        // given
        if (classNameToSet != null) {
            importModel.setClassName(classNameToSet);
        }
        // when
        String actual = importModel.getClassName();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getClassName_reflectsMirroredInstance() {
        // given – a source ImportModel with a known className
        ImportModel source = new ImportModel();
        String sourceClassName = "org.sample.Bar";
        source.setClassName(sourceClassName);
        // when – mirror the source into the test instance
        importModel.mirror(source);
        // then – the test instance should now expose the mirrored value
        assertEquals(sourceClassName, importModel.getClassName(), "After mirroring, getClassName should return the source's className");
    }

    @Test
    void getClassName_ofMakeNewInstance_isNull() {
        // when – create a fresh instance via the protected factory method
        ImportModel freshInstance = importModel.makeNewInstance();
        // then – a newly created ImportModel must have a null className
        assertNotNull(freshInstance, "makeNewInstance should never return null");
        assertNull(freshInstance.getClassName(), "A freshly created ImportModel from makeNewInstance should have null className");
    }
}

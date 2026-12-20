package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileFooter_Test{

    private DummyEncoder<String> encoderDefault;
    private DummyEncoder<String> encoderWithVal;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create instances using both available constructors
        encoderDefault = new DummyEncoder<>();
        encoderWithVal = new DummyEncoder<>("customValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify references to help GC (optional)
        encoderDefault = null;
        encoderWithVal = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void getFileFooter_returnsNullWhenNotSet() {
        // GIVEN: a freshly created encoder (no footer set)
        // WHEN
        String footer = encoderDefault.getFileFooter();
        // THEN
        assertNull(footer, "File footer should be null when not set");
    }

    @Test
    void getFileFooter_returnsValueAfterSet() {
        // GIVEN
        String expectedFooter = "myFooter" + System.lineSeparator();
        encoderWithVal.setFileFooter(expectedFooter);
        // WHEN
        String actualFooter = encoderWithVal.getFileFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter,
                "File footer getter should return the value that was set");
    }

    @Test
    void getFileFooter_isIndependentBetweenInstances() {
        // GIVEN
        String footer1 = "footerOne";
        String footer2 = "footerTwo";
        encoderDefault.setFileFooter(footer1);
        encoderWithVal.setFileFooter(footer2);
        // WHEN
        String result1 = encoderDefault.getFileFooter();
        String result2 = encoderWithVal.getFileFooter();
        // THEN
        assertEquals(footer1, result1, "First encoder should return its own footer");
        assertEquals(footer2, result2, "Second encoder should return its own footer");
    }
}
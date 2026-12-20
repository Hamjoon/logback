package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class StartEvent_getElementPath_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Location // XML location – not used by the test
    mockLocation;

    @Mock
    Iterator<Attribute> // attribute iterator – empty for simplicity
    mockAttrIter;

    // the path we will inject
    private ElementPath elementPath;

    // instance under test
    private StartEvent startEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a deterministic ElementPath instance
        List<String> parts = new ArrayList<>();
        parts.add("configuration");
        parts.add("appender");
        elementPath = new ElementPath(parts);
        // Ensure the mocked iterator behaves as an empty iterator
        when(mockAttrIter.hasNext()).thenReturn(false);
        // Create the StartEvent instance – the constructor is package‑private,
        // therefore we can call it directly from the same package.
        startEvent = new // name argument (arbitrary)
        StartEvent(// name argument (arbitrary)
        elementPath, "appender", mockAttrIter, mockLocation);
    }

    /**
     * Supplies a stream of ElementPath instances with varying internal state.
     */
    private static Stream<ElementPath> provideElementPaths() {
        // 1. Empty path
        ElementPath empty = new ElementPath(new ArrayList<>());
        // 2. Single‑part path
        List<String> single = new ArrayList<>();
        single.add("root");
        ElementPath singlePart = new ElementPath(single);
        // 3. Multi‑part path
        List<String> multi = new ArrayList<>();
        multi.add("configuration");
        multi.add("appender");
        multi.add("encoder");
        ElementPath multiPart = new ElementPath(multi);
        return Stream.of(empty, singlePart, multiPart);
    }

    // ----- tests -------------------------------------------------------------
    @Test
    @DisplayName("getElementPath() should return the ElementPath supplied at construction")
    void getElementPath_returnsSuppliedPath() {
        // when
        ElementPath result = startEvent.getElementPath();
        // then
        assertNotNull(result, "The returned ElementPath must not be null");
        assertSame(elementPath, result, "getElementPath() must return the exact instance that was passed to the constructor");
    }

    @Test
    @DisplayName("Modifying the returned ElementPath should affect the original instance")
    void getElementPath_returnsReferenceNotCopy()throws Exception {
        // when
        ElementPath returned = startEvent.getElementPath();
        // Use reflection to obtain the internal mutable list (the field is package‑private)
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> partList = (List<String>) partListField.get(returned);
        partList.add("newPart");
        // then
        ElementPath after = startEvent.getElementPath();
        @SuppressWarnings("unchecked")
        List<String> afterList = (List<String>) partListField.get(after);
        assertTrue(afterList.contains("newPart"), "The internal ElementPath should reflect modifications made through the returned reference");
    }

    /**
     * Parameterized test that verifies getElementPath() works for a variety
     * of ElementPath contents (empty, single part, multiple parts).
     */
    @ParameterizedTest(name = "elementPath with {0} parts should be returned unchanged")
    @MethodSource("provideElementPaths")
    @DisplayName("getElementPath() returns the exact instance for different path contents")
    void getElementPath_variousPaths(ElementPath pathUnderTest) {
        // Build a fresh StartEvent for each supplied path
        StartEvent event = new StartEvent(pathUnderTest, "anyName", mockAttrIter, mockLocation);
        // when
        ElementPath result = event.getElementPath();
        // then
        assertSame(pathUnderTest, result, "The method must return the same ElementPath instance that was injected");
    }

    @Test
    @DisplayName("getElementPath() should return null when the internal field is null")
    void getElementPath_whenInternalIsNull_returnsNull() {
        // Directly set the public field to null to simulate a missing path.
        startEvent.elementPath = null;
        // when
        ElementPath result = startEvent.getElementPath();
        // then
        assertNull(result, "When elementPath is null, getElementPath() must return null");
    }
}
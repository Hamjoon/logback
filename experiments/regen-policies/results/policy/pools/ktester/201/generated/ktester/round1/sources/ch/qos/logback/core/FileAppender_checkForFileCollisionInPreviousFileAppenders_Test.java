package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
// added import
// import ch.qos.logback.core.spi.Status;

@ExtendWith(MockitoExtension.class)
class FileAppender_checkForFileCollisionInPreviousFileAppenders_Test implements ContextAware {

    // the class under test
    private FileAppender<String> appender;

    @Mock
    private Context // Logback context used by the appender
    mockContext;

    // the map stored in the context
    private Map<String, String> collisionMap;

    // required by ContextAware implementation
    protected Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test – it will be returned by the mocked
        // Context when the appender asks for CoreConstants.FA_FILENAME_COLLISION_MAP.
        collisionMap = new HashMap<>();
        // Initialise the appender (using a concrete generic type) and inject the
        // mocked Context.
        appender = new FileAppender<>();
        appender.setContext(mockContext);
        appender.setName("currentAppender");
        // By default the appender will work with a non‑null file name; individual
        // tests can change it as needed.
        appender.setFile("myFile.log");
        // Mock the Context#getObject call to return our collisionMap.
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(collisionMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockContext);
    }

    /**
     * Provides arguments for the parameterised test covering the majority of
     * scenarios described in the JSON specification.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>fileName (String, may be null)</li>
     *   <li>initialMap (Map<String,String> or special objects)</li>
     *   <li>appenderName (String, may be null)</li>
     *   <li>expectedResult (Boolean or Class<? extends Throwable>)</li>
     *   <li>expectedErrorCalls (int) – how many times addErrorForCollision must be invoked</li>
     *   <li>mapShouldBeUpdated (boolean) – whether the map must contain the new entry after the call</li>
     *   <li>description (String) – for readability only</li>
     * </ul>
     */
    private static Stream<Arguments> collisionScenarios() {
        return Stream.of(Arguments.of("/var/log/app.log", Collections.emptyMap(), "myAppender", false, 0, true, "No collision, appender has a name – map should be updated"), Arguments.of("/var/log/app.log", Collections.emptyMap(), null, false, 0, false, "No collision, appender name is null – map must not be modified"), Arguments.of("/opt/logs/shared.log", Map.of("otherAppender", "/opt/logs/shared.log"), "currentAppender", true, 1, true, "Collision detected, appender has a name"), Arguments.of("/opt/logs/shared.log", Map.of("otherAppender", "/opt/logs/shared.log"), null, true, 1, false, "Collision detected, appender name is null"), Arguments.of("/var/log/shared.log", Map.of("appA", "/var/log/shared.log", "appB", "/var/log/shared.log"), "currentAppender", true, 2, true, "Multiple collisions – two error calls expected"), Arguments.of("", Collections.emptyMap(), "emptyFileAppender", false, 0, true, "Empty file name, no collision, appender has a name"), Arguments.of("", Map.of("otherAppender", ""), null, true, 1, false, "Empty file name, collision detected, appender name is null"), Arguments.of("/opt/logs/app.log", Map.of("myAppender", "/opt/logs/app.log"), "myAppender", true, 1, true, "Self‑collision – same appender already present"), Arguments.of("/new/path/app.log", Map.of("myAppender", "/old/path/app.log"), "myAppender", false, 0, true, "Overwrite existing entry – no collision"));
    }

    @Test
    void returnsFalseWhenFileNameIsNull() {
        // Arrange
        appender.setFile(null);
        // Act
        boolean result = appender.checkForFileCollisionInPreviousFileAppenders();
        // Assert
        assertFalse(result, "Method should return false when fileName is null");
        verify(mockContext, never()).getObject(anyString());
    }

    @Test
    void returnsFalseWhenCollisionMapIsNull() {
        // Arrange
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        // Act
        boolean result = appender.checkForFileCollisionInPreviousFileAppenders();
        // Assert
        assertFalse(result, "Method should return false when the collision map is null");
        verify(mockContext).getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void noCollisionDetectedAndMapIsUpdated() {
        // Arrange
        assertTrue(collisionMap.isEmpty(), "Pre‑condition: map should be empty");
        // Act
        boolean result = appender.checkForFileCollisionInPreviousFileAppenders();
        // Assert
        assertFalse(result, "No collision should be detected for a fresh map");
        assertEquals("myFile.log", collisionMap.get("currentAppender"), "Map must contain an entry for the current appender");
    }

    @Test
    void collisionDetectedAddsErrorAndReturnsTrue() {
        // Arrange
        collisionMap.put("earlierAppender", "myFile.log");
        FileAppender<String> spyAppender = spy(appender);
        doNothing().when(spyAppender).addErrorForCollision(anyString(), anyString(), anyString());
        // Act
        boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
        // Assert
        assertTrue(result, "Collision should be detected when another appender uses the same file");
        verify(spyAppender, times(1)).addErrorForCollision(eq("File"), eq("myFile.log"), eq("earlierAppender"));
        assertEquals("myFile.log", collisionMap.get("currentAppender"), "Current appender should be added to the map even when a collision occurs");
    }

    @ParameterizedTest(name = "{5}")
    @MethodSource("collisionScenarios")
    void parameterisedCollisionScenarios(String fileName, Map<String, String> initialMap, String appenderName, Object expectedResult, int expectedErrorCalls, boolean mapShouldBeUpdated, String description) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        appender.setFile(fileName);
        appender.setName(appenderName);
        collisionMap.clear();
        collisionMap.putAll(initialMap);
        FileAppender<String> spyAppender = spy(appender);
        doNothing().when(spyAppender).addErrorForCollision(anyString(), anyString(), anyString());
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expectedResult instanceof Boolean) {
            boolean result = spyAppender.checkForFileCollisionInPreviousFileAppenders();
            assertEquals(expectedResult, result, description);
            verify(spyAppender, times(expectedErrorCalls)).addErrorForCollision(eq("File"), eq(fileName), anyString());
            if (mapShouldBeUpdated) {
                assertEquals(fileName, collisionMap.get(appenderName), "Map must contain the new entry after successful processing");
            } else {
                assertEquals(initialMap.size(), collisionMap.size(), "Map size should remain unchanged");
            }
        } else if (expectedResult instanceof Class) {
            assertThrows((Class<? extends Throwable>) expectedResult, () -> appender.checkForFileCollisionInPreviousFileAppenders(), description);
        }
    }

    @Test
    void nullContextLeadsToNullPointerException() {
        // Arrange
        appender.setContext(null);
        appender.setFile("/tmp/log.txt");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> appender.checkForFileCollisionInPreviousFileAppenders(), "When context is null a NullPointerException must be thrown");
    }

    @Test
    void collisionMapOfWrongTypeCausesClassCastException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn("I am not a map");
        appender.setFile("/var/log/app.log");
        appender.setName("appenderB");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> appender.checkForFileCollisionInPreviousFileAppenders(), "A non‑map object in the context should trigger ClassCastException");
    }

    @Test
    void unmodifiableCollisionMapCausesUnsupportedOperationException() {
        // Arrange
        Map<String, String> unmodifiable = Collections.unmodifiableMap(Map.of("existing", "/some/other.log"));
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(unmodifiable);
        appender.setFile("/opt/logs/app.log");
        appender.setName("newAppender");
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> appender.checkForFileCollisionInPreviousFileAppenders(), "Attempting to put into an unmodifiable map must throw UnsupportedOperationException");
    }

    // -----------------------------------------------------------------
    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

    @Override
    public void addError(String msg) {
        // no‑op
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // no‑op
    }

    @Override
    public void addInfo(String msg) {
        // no‑op
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // no‑op
    }

    @Override
    public void addWarn(String msg) {
        // no‑op
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // no‑op
    }

    // The missing abstract method from ContextAware
//     @Override
//     public void addStatus(Status status) {
//         // no‑op – status handling is not needed for these unit tests
//     }
}
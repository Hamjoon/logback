package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_property_Test {

    private PropertyWrapperForScripts wrapper;

    private PropertyContainer localMock;

    private PropertyContainer contextMock;

    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the class under test and its collaborators
        wrapper = new PropertyWrapperForScripts();
        localMock = mock(PropertyContainer.class);
        contextMock = mock(PropertyContainer.class);
        wrapper.setPropertyContainers(localMock, contextMock);
        // mock the static OptionHelper class
        optionHelperMock = mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the static mock
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    /**
     * Supplies the arguments for {@link #property_branches(String, String, String, String)}.
     *
     * The JSON test cases are translated as:
     * <pre>
     *   key          → lookupResult → expected → description
     *   "app.name"   → "MyApp"      → "MyApp"  → defined in local container
     *   "log.level"  → "DEBUG"      → "DEBUG"  → defined only in context container
     *   "missing.key"→ null        → ""       → not defined anywhere
     *   null         → null        → ""       → null key
     *   ""           → null        → ""       → empty‑string key
     * </pre>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> propertyLookupProvider() {
        return Stream.of(Arguments.of("app.name", "MyApp", "The key \"app.name\" is defined in the local PropertyContainer; " + "OptionHelper.propertyLookup returns \"MyApp\", so the method should return that value.", "MyApp"), Arguments.of("log.level", "DEBUG", "The key is not present in the local container but is defined in the context " + "PropertyContainer. OptionHelper.propertyLookup resolves it to \"DEBUG\".", "DEBUG"), Arguments.of("missing.key", null, "The key does not exist in either the local or the context container. " + "OptionHelper.propertyLookup returns null, causing the method to return an empty string.", ""), Arguments.of(null, null, "A null key is passed. OptionHelper.propertyLookup treats a null key as not found " + "and returns null. The method should therefore return an empty string.", ""), Arguments.of("", null, "An empty string key is supplied. Assuming no container defines an empty‑key property, " + "OptionHelper.propertyLookup returns null, and the method returns an empty string.", ""));
    }

    @Test
    void property_returnsLookupValue_whenOptionHelperReturnsNonNull() {
        // given
        String key = "someKey";
        String expectedValue = "foundValue";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(expectedValue);
        // when
        String actual = wrapper.property(key);
        // then
        assertEquals(expectedValue, actual);
        // verify that the static method was indeed called with the expected arguments
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
    }

    @Test
    void property_returnsEmptyString_whenOptionHelperReturnsNull() {
        // given
        String key = "missingKey";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(null);
        // when
        String actual = wrapper.property(key);
        // then
        assertEquals("", actual);
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
    }

    /**
     * Parameterized test that covers all lookup branches:
     * <ul>
     *   <li>value found in the local container</li>
     *   <li>value found only in the context container</li>
     *   <li>key not found anywhere → empty string</li>
     *   <li>null key → empty string</li>
     *   <li>empty‑string key → empty string</li>
     * </ul>
     *
     * @param key          the key passed to {@code property()}
     * @param lookupResult what the mocked {@code OptionHelper.propertyLookup} should return
     * @param expected     the expected result of {@code wrapper.property(key)}
     */
    @ParameterizedTest(name = "{index} ⇒ key=''{0}'', expected=''{3}''")
    @MethodSource("propertyLookupProvider")
    void property_branches(String key, String lookupResult, String description, String expected) {
        // ---------------------------------------------------------------------
        // Arrange – stub the static helper according to the current test case
        // ---------------------------------------------------------------------
        // For a null key we have to use the isNull() matcher; otherwise we can
        // match the exact value.
        if (key == null) {
            optionHelperMock.when(() -> OptionHelper.propertyLookup(isNull(), eq(localMock), eq(contextMock))).thenReturn(lookupResult);
        } else {
            optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), eq(localMock), eq(contextMock))).thenReturn(lookupResult);
        }
        // ---------------------------------------------------------------------
        // Act – invoke the method under test
        // ---------------------------------------------------------------------
        String actual = wrapper.property(key);
        // ---------------------------------------------------------------------
        // Assert – verify the returned value and that the static method was called
        // ---------------------------------------------------------------------
        assertEquals(expected, actual, description);
        // Verify that the static method was invoked with the exact arguments we
        // configured. Using the same matcher logic as in the stubbing.
        if (key == null) {
            optionHelperMock.verify(() -> OptionHelper.propertyLookup(isNull(), eq(localMock), eq(contextMock)));
        } else {
            optionHelperMock.verify(() -> OptionHelper.propertyLookup(eq(key), eq(localMock), eq(contextMock)));
        }
    }
}
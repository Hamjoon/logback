import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperties_Test {

    /**
     * Mocked ContextAware – required by the API but not exercised directly.
     */
    @Mock
    ContextAware mockContextAware;

    /**
     * Keys used in the tests – kept in a static array for easy cleanup.
     */
    private static final String[] TEST_KEYS = new String[] { "optHelperTest.key1", "optHelperTest.key2" };

    class LocalNullKeyProperties extends Properties {

        @Override
        public Set<Object> keySet() {
            return new HashSet<>(Collections.singletonList(null));
        }
    }

    /**
     * Helper class that pretends to have a {@code null} key in its key set.
     */
    class NullKeyProperties extends Properties {

        @Override
        public Set<Object> keySet() {
            return new HashSet<>(Collections.singletonList(null));
        }
    }

//     class LocalNullKeyProperties extends Properties {

        @Override
        public Set<Object> keySet() {
            return new HashSet<>(Collections.singletonList(null));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean slate before each test.
        for (String key : TEST_KEYS) {
            System.clearProperty(key);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any properties that might have been set during the test.
        for (String key : TEST_KEYS) {
            System.clearProperty(key);
        }
    }

//     @Test
//     void setSystemProperties_populatesSystemProperties() {
//         // GIVEN
//         Properties props = new Properties();
//         props.setProperty(TEST_KEYS[0], "value1");
//         props.setProperty(TEST_KEYS[1], "value2");
//         // WHEN
//         OptionHelper.setSystemProperties(mockContextAware, props);
//         // THEN
//         assertEquals("value1", System.getProperty(TEST_KEYS[0]), "System property for key1 should be set to the supplied value");
//         assertEquals("value2", System.getProperty(TEST_KEYS[1]), "System property for key2 should be set to the supplied value");
//     }

//     @Test
//     void setSystemProperties_overwritesExistingSystemProperties() {
//         // GIVEN
//         System.setProperty(TEST_KEYS[0], "oldValue");
//         Properties props = new Properties();
//         props.setProperty(TEST_KEYS[0], "newValue");
//         // WHEN
//         OptionHelper.setSystemProperties(mockContextAware, props);
//         // THEN
//         assertEquals("newValue", System.getProperty(TEST_KEYS[0]), "Existing system property should be overwritten by the new value");
//     }

//     @Test
//     void setSystemProperties_ignoresNullValues() {
//         // GIVEN
//         Properties props = new Properties();
//         // Properties#setProperty does not accept null, so we use put directly.
//         props.put(TEST_KEYS[0], null);
//         // WHEN
//         OptionHelper.setSystemProperties(mockContextAware, props);
//         // THEN
//         // According to the contract of OptionHelper.setSystemProperty, a null value
//         // should not result in a system property entry. We verify that the key is absent.
//         assertNull(System.getProperty(TEST_KEYS[0]), "System property should not be created when the supplied value is null");
//     }

//     @Test
//     void setSystemProperties_handlesEmptyPropertiesGracefully() {
//         // GIVEN
//         Properties emptyProps = new Properties();
//         // WHEN / THEN – no exception should be thrown and no system properties should be added.
//         assertDoesNotThrow(() -> OptionHelper.setSystemProperties(mockContextAware, emptyProps), "Calling setSystemProperties with an empty Properties instance must not throw");
//         for (String key : TEST_KEYS) {
//             assertNull(System.getProperty(key), "No system property should be created for key: " + key);
//         }
//     }

//     @Test
//     void setSystemProperties_delegatesToSetSystemProperty_multipleEntries() {
//         // GIVEN
//         Properties props = new Properties();
//         props.setProperty("host", "localhost");
//         props.setProperty("port", "8080");
//         props.setProperty("mode", "prod");
//         // Use static mocking with CALLS_REAL_METHODS so that the method under test
//         // executes its real code while we can verify the static helper method.
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS))) {
//             // WHEN
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // THEN – verify that setSystemProperty is invoked exactly three times with
//             // the expected arguments.
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "host", "localhost"), times(1));
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "port", "8080"), times(1));
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "mode", "prod"), times(1));
//             // no other calls should happen
//             mocked.verifyNoMoreInteractions();
//         }
//     }

//     @Test
//     void setSystemProperties_nullContextAware_throwsNullPointerException() {
//         // GIVEN
//         Properties props = new Properties();
//         props.setProperty("key", "value");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(null, props), "Passing a null ContextAware should result in NullPointerException");
//     }

//     @Test
//     void setSystemProperties_nullProperties_throwsNullPointerException() {
//         // GIVEN
//         // props is null
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(mockContextAware, null), "Passing a null Properties instance should result in NullPointerException");
//     }

//     @Test
//     void setSystemProperties_emptyProperties_doesNotCallSetSystemProperty() {
//         // GIVEN
//         Properties emptyProps = new Properties();
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS))) {
//             // WHEN
//             OptionHelper.setSystemProperties(mockContextAware, emptyProps);
//             // THEN – verify that the delegation method is never invoked.
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void setSystemProperties_propertyWithNullValue_isForwarded() {
//         // GIVEN
//         Properties props = new Properties();
//         // direct put to allow null value
//         props.put("empty", null);
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS))) {
//             // WHEN
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // THEN – verify that the null value is passed through unchanged.
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "empty", null), times(1));
//         }
//     }

//     @Test
//     void setSystemProperties_nonStringKey_throwsClassCastException() {
//         // GIVEN
//         Properties props = new Properties();
//         // Insert an Integer key – Properties (Hashtable) accepts Object keys.
//         props.put(1, "one");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props), "A non‑String key should cause a ClassCastException when cast to String");
//     }

//     @Test
//     void setSystemProperties_nullKey_throwsNullPointerException() {
//         // GIVEN
//         // Custom Properties subclass that returns a Set containing a null key.
//         class LocalNullKeyProperties extends Properties {
// 
//             @Override
//             public Set<Object> keySet() {
//                 return new HashSet<>(Collections.singletonList(null));
//             }
//         }
//         Properties props = new LocalNullKeyProperties();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props), "A null key in the keySet should cause NullPointerException when getProperty(null) is invoked");
//     }
}
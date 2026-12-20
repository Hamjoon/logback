import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
// import java.util.concurrent.ConcurrentModificationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperties_Test {

    /**
     * Mocked {@link ContextAware} that will be passed to the method under test.
     */
    @Mock
    ContextAware mockContextAware;

    /**
     * Keys that are used during the tests – they are cleared after each test.
     */
    private static final String KEY1 = "optHelperTest.key1";

    private static final String KEY2 = "optHelperTest.key2";

    private static final String NULL_KEY = "optHelperTest.nullKey";

    class ModifyingProps extends Properties {

        private boolean modified = false;

        @Override
        public Set<Object> keySet() {
            Set<Object> original = super.keySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Object> iterator() {
                    Iterator<Object> it = original.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Object next() {
                            Object next = it.next();
                            if (!modified) {
                                ModifyingProps.this.put("newKey", "newVal");
                                modified = true;
                            }
                            return next;
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

    class NullKeySetProps extends Properties {

        @Override
        public Set<Object> keySet() {
            return null;
        }
    }

    /**
     * A {@link Properties} implementation that adds a new entry during iteration.
     */
    class ModifyingProperties extends Properties {

        private boolean modified = false;

        @Override
        public Set<Object> keySet() {
            Set<Object> original = super.keySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Object> iterator() {
                    Iterator<Object> it = original.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Object next() {
                            Object next = it.next();
                            if (!modified) {
                                // Introduce a structural change during iteration.
                                ModifyingProperties.this.put("newKey", "newVal");
                                modified = true;
                            }
                            return next;
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

    /**
     * A {@link Properties} implementation whose {@code keySet()} returns {@code null}.
     */
    class NullKeySetProperties extends Properties {

        @Override
        public Set<Object> keySet() {
            return null;
        }
    }

//     class ModifyingProps extends Properties {

        private boolean modified = false;

        @Override
        public Set<Object> keySet() {
            Set<Object> original = super.keySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Object> iterator() {
                    Iterator<Object> it = original.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Object next() {
                            Object next = it.next();
                            if (!modified) {
                                ModifyingProps.this.put("newKey", "newVal");
                                modified = true;
                            }
                            return next;
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

//     class NullKeySetProps extends Properties {

        @Override
        public Set<Object> keySet() {
            return null;
        }
    }

    /**
     * A {@link Properties} implementation whose {@code keySet()} returns {@code null}.
     */
    @BeforeEach
    void setupBeforeEach() {
        System.clearProperty(KEY1);
        System.clearProperty(KEY2);
        System.clearProperty(NULL_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        System.clearProperty(KEY1);
        System.clearProperty(KEY2);
        System.clearProperty(NULL_KEY);
    }

    /**
     * Verify that each property entry results in a call to the static
     * {@code setSystemProperty} method and that the corresponding system property
     * is set.
     */
//     @Test
//     void setSystemProperties_setsAllProvidedProperties() {
//         // given
//         Properties props = new Properties();
//         props.setProperty(KEY1, "value1");
//         props.setProperty(KEY2, "value2");
//         // when & then (static method verification)
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, KEY1, "value1"));
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, KEY2, "value2"));
//         }
//         // then (system property side‑effects)
//         assertEquals("value1", System.getProperty(KEY1));
//         assertEquals("value2", System.getProperty(KEY2));
//     }

    /**
     * Verify that a {@code null} value results in the removal of the corresponding
     * system property (i.e., the property is not present after the call).
     */
//     @Test
//     void setSystemProperties_handlesNullValuesByClearingSystemProperty() {
//         // given
//         System.setProperty(NULL_KEY, "toBeRemoved");
//         Properties props = new Properties();
//         // Using {@code put} because {@code setProperty} does not accept null values.
//         props.put(NULL_KEY, null);
//         // when & then (static method verification)
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), isNull())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, NULL_KEY, null));
//         }
//         // then (system property side‑effects)
//         assertNull(System.getProperty(NULL_KEY), "System property should be cleared when a null value is supplied");
//     }

//     @Test
//     void setSystemProperties_nullPropertiesArgumentDoesNothing() {
//         // GIVEN: a null Properties reference
//         Properties props = null;
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             // When setSystemProperties is called with null, the static helper must not be invoked.
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // THEN: no interaction with setSystemProperty
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void setSystemProperties_nullContextAwareIsPassedThrough() {
//         Properties props = new Properties();
//         props.setProperty("env", "prod");
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(isNull(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(null, props);
//             mocked.verify(() -> OptionHelper.setSystemProperty(null, "env", "prod"));
//         }
//         // The real implementation also sets the system property, verify side‑effect.
//         assertEquals("prod", System.getProperty("env"));
//         System.clearProperty("env");
//     }

//     @Test
//     void setSystemProperties_emptyPropertiesInvokesNoCalls() {
//         Properties empty = new Properties();
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             OptionHelper.setSystemProperties(mockContextAware, empty);
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void setSystemProperties_propertyWithNullValueIsForwarded() {
//         Properties props = new Properties();
//         // null value allowed via put()
//         props.put("path", null);
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), isNull())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "path", null));
//         }
//         // The real method clears the property, ensure it is not present.
//         assertNull(System.getProperty("path"));
//     }

//     @Test
//     void setSystemProperties_nonStringKeyThrowsClassCastException() {
//         Properties props = new Properties();
//         // Insert a non‑String key (Integer).  The underlying map accepts it.
//         props.put(123, "value");
//         // The method casts the key to String, which should cause a ClassCastException.
//         assertThrows(ClassCastException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props));
//     }

//     @Test
//     void setSystemProperties_specialCharactersArePreserved() {
//         Properties props = new Properties();
//         props.setProperty("k ey", "sp@ce");
//         props.setProperty("unicode", "µñïçødë");
//         props.setProperty("json", "{\"a\":1}");
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             // Allow real method execution for side‑effects.
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "k ey", "sp@ce"));
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "unicode", "µñïçødë"));
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "json", "{\"a\":1}"));
//         }
//         // Verify that the system properties contain the exact values.
//         assertEquals("sp@ce", System.getProperty("k ey"));
//         assertEquals("µñïçødë", System.getProperty("unicode"));
//         assertEquals("{\"a\":1}", System.getProperty("json"));
//     }

//     @Test
//     void setSystemProperties_largeNumberOfEntries() {
//         final int COUNT = 1000;
//         Properties props = new Properties();
//         for (int i = 0; i < COUNT; i++) {
//             props.setProperty("k" + i, "v" + i);
//         }
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             // Spy on the static method but delegate to the real implementation.
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // Verify that the method was called exactly COUNT times.
//             mocked.verify(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString()), times(COUNT));
//         }
//         // Spot‑check a few system properties to ensure side‑effects occurred.
//         assertEquals("v0", System.getProperty("k0"));
//         assertEquals("v999", System.getProperty("k999"));
//         // Cleanup
//         for (int i = 0; i < COUNT; i++) {
//             System.clearProperty("k" + i);
//         }
//     }

//     @Test
//     void setSystemProperties_duplicateKeyKeepsLastValue() {
//         Properties props = new Properties();
//         props.setProperty("dup", "first");
//         // Overwrite with second value – Properties retains the last mapping.
//         props.setProperty("dup", "second");
//         try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // Only one invocation expected, with the final value.
//             mocked.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "dup", "second"));
//             mocked.verifyNoMoreInteractions();
//         }
//         assertEquals("second", System.getProperty("dup"));
//         System.clearProperty("dup");
//     }

//     @Test
//     void setSystemProperties_nullKeyThrowsNullPointerException() {
//         Properties props = new Properties();
//         // Directly insert a null key – Properties permits it via put().
//         props.put(null, "someValue");
//         // The for‑each loop will attempt to cast null to String and then call
//         // getProperty(null) which throws NPE.
//         assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props));
//     }

//     @Test
//     void setSystemProperties_concurrentModificationDuringIteration() {
//         // Custom Properties that adds a new entry on the first iterator.next()
//         class ModifyingProps extends Properties {
// 
//             private boolean modified = false;
// 
//             @Override
//             public Set<Object> keySet() {
//                 Set<Object> original = super.keySet();
//                 return new AbstractSet<>() {
// 
//                     @Override
//                     public Iterator<Object> iterator() {
//                         Iterator<Object> it = original.iterator();
//                         return new Iterator<>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return it.hasNext();
//                             }
// 
//                             @Override
//                             public Object next() {
//                                 Object next = it.next();
//                                 if (!modified) {
//                                     ModifyingProps.this.put("newKey", "newVal");
//                                     modified = true;
//                                 }
//                                 return next;
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return original.size();
//                     }
//                 };
//             }
//         }
//         ModifyingProps props = new ModifyingProps();
//         props.setProperty("a", "1");
//         props.setProperty("b", "2");
//         // Expect a ConcurrentModificationException when the iterator detects the change.
//         assertThrows(ConcurrentModificationException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props));
//     }

//     @Test
//     void setSystemProperties_keySetReturnsNullThrowsNullPointerException() {
//         // Subclass that deliberately returns null from keySet()
//         class NullKeySetProps extends Properties {
// 
//             @Override
//             public Set<Object> keySet() {
//                 return null;
//             }
//         }
//         Properties props = new NullKeySetProps();
//         props.setProperty("any", "value");
//         // The enhanced for‑loop receives a null iterable → NPE.
//         assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(mockContextAware, props));
//     }
}
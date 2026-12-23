package icbm.classic.config.util;


import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

class ResourceConfigListTest {

    @ParameterizedTest
    @MethodSource("compareData")
    void compare(ResourceConfigEntry a, ResourceConfigEntry b, int result) {

        final ResourceConfigList configList = new StubbedList("stub", (c) -> {});
        Assertions.assertEquals(result, configList.compare(a, b));
    }

    private static Stream<Arguments> compareData() {
        return Stream.of(
            Arguments.of(new ResourceConfigEntry("test", 1, null), new ResourceConfigEntry("test", 0, null), -1),
            Arguments.of(new ResourceConfigEntry("test", 0, null), new ResourceConfigEntry("test", 1, null), 1),
            Arguments.of(new ResourceConfigEntry("test", 0, null), new ResourceConfigEntry("test", 0, null), 0)
        );
    }

    @Test
    void sort() {

        final ResourceConfigList configList = new StubbedList("stub", (c) -> {});

        final List<ResourceConfigEntry> list = new ArrayList();
        list.add(new ResourceConfigEntry("test", 3, null));
        list.add(new ResourceConfigEntry("test", 17, null));
        list.add(new ResourceConfigEntry("test", 8, null));
        list.add(new ResourceConfigEntry("test", null, null));
        list.add(new ResourceConfigEntry("test", 1, null));
        list.add(new ResourceConfigEntry("test", -1, null));
        list.add(new ResourceConfigEntry("test", null, null));

        configList.sort(list);

        final List<ResourceConfigEntry> expected = new ArrayList();
        expected.add(new ResourceConfigEntry("test", 19, null));
        expected.add(new ResourceConfigEntry("test", 18, null));
        expected.add(new ResourceConfigEntry("test", 17, null));
        expected.add(new ResourceConfigEntry("test", 8, null));
        expected.add(new ResourceConfigEntry("test", 3, null));
        expected.add(new ResourceConfigEntry("test", 1, null));
        expected.add(new ResourceConfigEntry("test", -1, null));
        Assertions.assertEquals(expected, list);
    }

    @ParameterizedTest
    @MethodSource("getDomainValueData")
    void getDomainValue(String domain, ResourceLocation input, boolean expected) {
        final String content = "tree_cat";
        final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
            @Override
            protected ResourceLocation getContentKey(Object o) {
                Assertions.assertEquals(content, o);
                return input;
            }
        };
        final Function matcher = configList.getDomainValue(domain, 3);
        if(expected) {
            Assertions.assertEquals(3, matcher.apply(content));
        }
        else {
            Assertions.assertNull(matcher.apply(content));
        }
    }

    private static Stream<Arguments> getDomainValueData() {
        return Stream.of(
            Arguments.of("minecraft", new ResourceLocation("minecraft", "stone"), true),
            Arguments.of("minecraft", new ResourceLocation("minecraft", "tree"), true),
            Arguments.of("Minecraft", new ResourceLocation("minecraft", "tree"), true),
            Arguments.of("MiNecRaft", new ResourceLocation("minecraft", "tree"), true),
            Arguments.of("minecraf", new ResourceLocation("minecraft", "tree"), false),
            Arguments.of("inecraft", new ResourceLocation("minecraft", "tree"), false)
        );
    }

    @ParameterizedTest
    @MethodSource("getSimpleValueData")
    void getSimpleValue(ResourceLocation key, ResourceLocation input, boolean expected) {
        final String content = "tree_cat";
        final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
            @Override
            protected ResourceLocation getContentKey(Object o) {
                Assertions.assertEquals(content, o);
                return input;
            }
        };
        final Function matcher = configList.getSimpleValue(key, 3);
        if(expected) {
            Assertions.assertEquals(3, matcher.apply(content));
        }
        else {
            Assertions.assertNull(matcher.apply(content));
        }
    }

    private static Stream<Arguments> getSimpleValueData() {
        return Stream.of(
            Arguments.of(new ResourceLocation("minecraft", "stone"), new ResourceLocation("minecraft", "stone"), true),
            Arguments.of(new ResourceLocation("minecraft", "stone"), new ResourceLocation("minecraft", "log"), false),
            Arguments.of(new ResourceLocation("minecraft", "stone"), new ResourceLocation("mod", "stone"), false),
            Arguments.of(new ResourceLocation("minecraft", "stone"), new ResourceLocation("minecraft", "stone1"), false)
        );
    }

    private static Stream<Arguments> fuzzyMatcherData() {
        return Stream.of(
            Arguments.of("stone~", new ResourceLocation("minecraft", "stone_tube"), true),
            Arguments.of("stone~", new ResourceLocation("minecraft", "dark_stone"), false),
            Arguments.of("~stone", new ResourceLocation("minecraft", "dark_stone"), true),
            Arguments.of("~stone", new ResourceLocation("minecraft", "stone_tube"), false),
            Arguments.of("~stone~", new ResourceLocation("minecraft", "dark_stone"), true),
            Arguments.of("~stone~", new ResourceLocation("minecraft", "stone_tube"), true),
            Arguments.of("~stone~", new ResourceLocation("minecraft", "log"), false),
            Arguments.of("~stone~", new ResourceLocation("other", "dark_stone"), false)
        );
    }

    @Nested
    class HandleEntryTests {
        @Test
        void noMatches() {

            // Arrange
            final String entry = "@tree(minecraft:stone)";
            final boolean[] wasCalled = new boolean[]{false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected void issue(String source, String ent, String error, boolean isError) {
                    wasCalled[0] = true;
                    Assertions.assertEquals("test", source);
                    Assertions.assertEquals(entry, ent);
                    Assertions.assertEquals("Unknown format", error);
                    Assertions.assertTrue(isError);
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 0);

            // Assert
            Assertions.assertFalse(result);

            final Map<ResourceLocation, List<ResourceConfigEntry>> expected = new HashMap();
            Assertions.assertEquals(expected, configList.contentMatchers);
        }

        @Test
        void keyValueRegex() {

            // Arrange
            final Function fun = (v) -> true;
            final ResourceLocation key = new ResourceLocation("minecraft", "stone");

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                //Work around as Mockito.spy is breaking code-coverage
                @Override
                protected Function getSimpleValue(ResourceLocation targetKey, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals(key, targetKey);
                    Assertions.assertNull(o);
                    return fun;
                }
            };

            final String entry = "minecraft:stone";

            // Act
            final boolean result = configList.handleEntry("test", entry, 0);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);
            final Map<ResourceLocation, List<ResourceConfigEntry>> expected = new HashMap();
            expected.put(key, Collections.singletonList(new ResourceConfigEntry("resource_simple",0, fun).setKey(key)));
            Assertions.assertEquals(expected, configList.contentMatchers);
        }

        @ParameterizedTest
        @MethodSource("icbm.classic.config.util.ResourceConfigListTest#fuzzyMatcherData")
        void fuzzyEntryMatchesExpectedPath(String pathPattern, ResourceLocation contentKey, boolean expected) {
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected ResourceLocation getContentKey(Object content) {
                    return (ResourceLocation) content;
                }

                @Override
                protected Object parseValue(String source, String entry, String value) {
                    return value;
                }
            };

            Assertions.assertTrue(configList.handleEntry("test", "minecraft:" + pathPattern + "=matched", 0));

            Assertions.assertTrue(configList.contentMatchers.isEmpty());
            Assertions.assertEquals(1, configList.fuzzyMatchers.size());
            Assertions.assertTrue(configList.generalMatchers.isEmpty());
            Assertions.assertEquals(expected ? "matched" : null, configList.getValue(contentKey));
        }

        @Test
        void exactEntryTakesPrecedenceOverFuzzyEntry() {
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected ResourceLocation getContentKey(Object content) {
                    return (ResourceLocation) content;
                }

                @Override
                protected Object parseValue(String source, String entry, String value) {
                    return value;
                }
            };

            Assertions.assertTrue(configList.handleEntry("test", "minecraft:~stone~=fuzzy", 0));
            Assertions.assertTrue(configList.handleEntry("test", "minecraft:stone=exact", 0));

            Assertions.assertEquals("exact", configList.getValue(new ResourceLocation("minecraft", "stone")));
            Assertions.assertEquals("fuzzy", configList.getValue(new ResourceLocation("minecraft", "dark_stone")));
        }

        @Test
        void malformedFuzzyEntryIsReportedAndSkipped() {
            final List<String> errors = new ArrayList<>();
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected void issue(String source, String entry, String message, boolean isError) {
                    Assertions.assertTrue(isError);
                    errors.add(message);
                }

                @Override
                protected Object parseValue(String source, String entry, String value) {
                    return value;
                }
            };

            for (String pattern : Arrays.asList("~", "~~", "~~~")) {
                Assertions.assertTrue(configList.handleEntry("test", "minecraft:" + pattern + "=matched", 0));
            }

            Assertions.assertEquals(3, errors.size());
            Assertions.assertTrue(errors.get(0).contains("minecraft:~"));
            Assertions.assertTrue(errors.get(1).contains("minecraft:~~"));
            Assertions.assertTrue(errors.get(2).contains("minecraft:~~~"));
            Assertions.assertTrue(configList.contentMatchers.isEmpty());
            Assertions.assertTrue(configList.generalMatchers.isEmpty());
        }

        @Test
        void uppercaseFuzzyEntryIsNormalizedAndWarned() {
            final List<String> warnings = new ArrayList<>();
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected void issue(String source, String entry, String message, boolean isError) {
                    Assertions.assertFalse(isError);
                    warnings.add(message);
                }

                @Override
                protected ResourceLocation getContentKey(Object content) {
                    return (ResourceLocation) content;
                }

                @Override
                protected Object parseValue(String source, String entry, String value) {
                    return value;
                }
            };

            Assertions.assertTrue(configList.handleEntry("test", "MiNeCrAfT:~StOnE~=matched", 0));

            Assertions.assertEquals(Collections.singletonList("Resource identifier 'MiNeCrAfT:~StOnE~' normalized to 'minecraft:~stone~'"), warnings);
            Assertions.assertEquals("matched", configList.getValue(new ResourceLocation("minecraft", "dark_stone")));
        }

        @Test
        void uppercaseResourceLocationIsNormalizedAndWarned() {
            final ResourceLocation key = new ResourceLocation("minecraft", "stone");
            final List<String> warnings = new ArrayList<>();
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected void issue(String source, String entry, String message, boolean isError) {
                    Assertions.assertFalse(isError);
                    warnings.add(message);
                }

                @Override
                protected Function getSimpleValue(ResourceLocation targetKey, @Nullable Object value) {
                    Assertions.assertEquals(key, targetKey);
                    return content -> "matched";
                }
            };

            Assertions.assertTrue(configList.handleEntry("test", "MiNeCrAfT:StOnE", 0));

            Assertions.assertTrue(configList.contentMatchers.containsKey(key));
            Assertions.assertEquals(Collections.singletonList("Resource identifier 'MiNeCrAfT:StOnE' normalized to 'minecraft:stone'"), warnings);
        }

        @Test
        void uppercaseDomainIsNormalizedAndWarned() {
            final List<String> warnings = new ArrayList<>();
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected void issue(String source, String entry, String message, boolean isError) {
                    Assertions.assertFalse(isError);
                    warnings.add(message);
                }

                @Override
                protected Function getDomainValue(String domain, @Nullable Object value) {
                    Assertions.assertEquals("minecraft", domain);
                    return content -> "matched";
                }
            };

            Assertions.assertTrue(configList.handleEntry("test", "@domain:MINECRAFT", 0));

            Assertions.assertEquals(Collections.singletonList("Resource domain 'MINECRAFT' normalized to 'minecraft'"), warnings);
        }

        @Test
        void keyValueRegex_withValue() {

            // Arrange
            final String entry = "minecraft:stone=578";
            final Function fun = (v) -> true;
            final ResourceLocation key = new ResourceLocation("minecraft", "stone");

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                //Work around as Mockito.spy is breaking code-coverage
                @Override
                protected Function getSimpleValue(ResourceLocation targetKey, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals(key, targetKey);
                    Assertions.assertEquals(578, o);
                    return fun;
                }

                @Override
                protected Object parseValue(String source, String entry, String value) {
                    assert value != null;
                    return Integer.parseInt(value);
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 0);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);
            final Map<ResourceLocation, List<ResourceConfigEntry>> expected = new HashMap();
            expected.put(key, Collections.singletonList(new ResourceConfigEntry("resource_simple", 0, fun).setKey(key)));
            Assertions.assertEquals(expected, configList.contentMatchers);
        }

        @Test
        void keyValueRegex_rejected() {
            // Arrange
            final String entry = "minecraft:stone";
            final ResourceLocation key = new ResourceLocation("minecraft", "stone");

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected Function getSimpleValue(ResourceLocation targetKey, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals(key, targetKey);
                    Assertions.assertNull(o);
                    return null; // null is rejected, usually means key is not found
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 0);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);
            final Map<ResourceLocation, List<ResourceConfigEntry>> expected = new HashMap();
            Assertions.assertEquals(expected, configList.contentMatchers);
        }

        @Test
        void sortingRegex() {
            // Arrange
            final String entry = "@sort(3,minecraft:stone)";
            final Function fun = (v) -> true;
            final ResourceLocation key = new ResourceLocation("minecraft", "stone");

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected Function getSimpleValue(ResourceLocation targetKey, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals(key, targetKey);
                    Assertions.assertNull(o);
                    return fun;
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 33);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);

            final Map<ResourceLocation, List<ResourceConfigEntry>> expected = new HashMap();
            expected.put(key, Collections.singletonList(new ResourceConfigEntry("resource_simple", 3, fun).setKey(key)));

            Assertions.assertEquals(expected, configList.contentMatchers);
        }

        @Test
        void domainRegex() {
            // Arrange
            final String entry = "@domain:minecraft";
            final Function fun = (v) -> true;

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected Function getDomainValue(String domain, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals("minecraft", domain);
                    Assertions.assertNull(o);
                    return fun;
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 3);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);
            Assertions.assertEquals(Collections.singletonList(new ResourceConfigEntry("resource_domain", 3, fun)), configList.generalMatchers);
        }

        @Test
        void domainRegex_rejected() {
            final String entry = "@domain:minecraft";

            final boolean[] wasCalled = {false};
            final ResourceConfigList configList = new StubbedList("stub", (c) -> {}) {
                @Override
                protected Function getDomainValue(String domain, @Nullable Object o) {
                    wasCalled[0] = true;
                    Assertions.assertEquals("minecraft", domain);
                    Assertions.assertNull(o);
                    return null; // null is rejected
                }
            };

            // Act
            final boolean result = configList.handleEntry("test", entry, 30);

            // Assert
            Assertions.assertTrue(wasCalled[0]);
            Assertions.assertTrue(result);
            Assertions.assertEquals(Collections.emptyList(), configList.generalMatchers);
        }
    }

    public static class StubbedList extends ResourceConfigList {

        public StubbedList(String name, Consumer reloadCallback) {
            super(name, "www.config.url", reloadCallback);
            addMatcher(KEY_VALUE_REGEX, this::handleSimple);
        }

        @Override
        protected boolean isDomainValid(String domain) {
            return true;
        }

        @Override
        protected ResourceLocation getContentKey(Object o) {
            return null;
        }

        @Override
        protected Object parseValue(String source, String entry, String value) {
            return null;
        }
    }
}
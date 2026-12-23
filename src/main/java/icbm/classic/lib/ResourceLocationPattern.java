package icbm.classic.lib;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ResourceLocationException;

import java.util.Locale;

public final class ResourceLocationPattern {

    private enum MatchType {
        EXACT,
        PREFIX,
        SUFFIX,
        CONTAINS
    }

    private final String namespace;
    private final String path;
    private final MatchType matchType;
    private final ResourceLocation exactKey;

    private ResourceLocationPattern(String namespace, String path, MatchType matchType, ResourceLocation exactKey) {
        this.namespace = namespace;
        this.path = path;
        this.matchType = matchType;
        this.exactKey = exactKey;
    }

    public static ResourceLocationPattern parse(String namespace, String path) {
        final String normalizedNamespace = namespace.toLowerCase(Locale.ROOT);
        final String normalizedPath = path.toLowerCase(Locale.ROOT);
        final MatchType matchType;
        final String matchPath;

        if (normalizedPath.length() > 1 && normalizedPath.startsWith("~") && normalizedPath.endsWith("~")) {
            matchType = MatchType.CONTAINS;
            matchPath = normalizedPath.substring(1, normalizedPath.length() - 1);
        }
        else if (normalizedPath.startsWith("~")) {
            matchType = MatchType.SUFFIX;
            matchPath = normalizedPath.substring(1);
        }
        else if (normalizedPath.endsWith("~")) {
            matchType = MatchType.PREFIX;
            matchPath = normalizedPath.substring(0, normalizedPath.length() - 1);
        }
        else {
            final ResourceLocation exactKey = new ResourceLocation(normalizedNamespace, normalizedPath);
            return new ResourceLocationPattern(normalizedNamespace, normalizedPath, MatchType.EXACT, exactKey);
        }

        if (matchPath.isEmpty()) {
            throw new ResourceLocationException("Fuzzy resource path cannot be empty");
        }
        new ResourceLocation(normalizedNamespace, matchPath);
        return new ResourceLocationPattern(normalizedNamespace, matchPath, matchType, null);
    }

    public String getNamespace() {
        return namespace;
    }

    public boolean isFuzzy() {
        return matchType != MatchType.EXACT;
    }

    public ResourceLocation getExactKey() {
        return exactKey;
    }

    public boolean matches(ResourceLocation candidate) {
        if (!namespace.equals(candidate.getNamespace())) {
            return false;
        }

        switch (matchType) {
            case EXACT:
                return exactKey.equals(candidate);
            case PREFIX:
                return candidate.getPath().startsWith(path);
            case SUFFIX:
                return candidate.getPath().endsWith(path);
            case CONTAINS:
                return candidate.getPath().contains(path);
            default:
                throw new IllegalStateException("Unknown resource path match type " + matchType);
        }
    }
}
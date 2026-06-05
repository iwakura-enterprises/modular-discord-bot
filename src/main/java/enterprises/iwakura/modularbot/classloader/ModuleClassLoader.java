package enterprises.iwakura.modularbot.classloader;

import enterprises.iwakura.modularbot.base.Module;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.List;

/**
 * {@link Module}'s class loader
 */
public final class ModuleClassLoader extends URLClassLoader {

    static {
        ClassLoader.registerAsParallelCapable();
    }

    private final List<ClassLoader> otherClassLoaders;

    /**
     * Creates new class loader for specified jar file with specified {@link ClassLoader} as parent
     *
     * @param jarFiles          Jar Files
     * @param parent            Parent {@link ClassLoader}
     * @param otherClassLoaders Other module's {@link ClassLoader}s
     *
     * @throws MalformedURLException If the jar file could not be converted to URL
     */
    public ModuleClassLoader(List<Path> jarFiles, ClassLoader parent, List<ClassLoader> otherClassLoaders) throws MalformedURLException {
        super(jarFiles.stream().map(path -> {
            try {
                return path.toUri().toURL();
            } catch (MalformedURLException e) {
                throw new RuntimeException("Failed to convert path %s to URL".formatted(path), e);
            }
        }).toArray(URL[]::new), parent);
        this.otherClassLoaders = otherClassLoaders;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        // Delegate Kotlin stdlib classes to parent to avoid classloader conflicts
        if (name.startsWith("kotlin.")) {
            return getParent().loadClass(name);
        }

        // If the class is loaded by this class loader, e.g., it is module's class, return it
        try {
            Class<?> result = super.loadClass(name, resolve);

            if (result.getClassLoader() == this) {
                return result;
            }
        } catch (ClassNotFoundException ignored) {
        }

        // Load other module's class
        synchronized (otherClassLoaders) {
            for (ClassLoader otherClassLoader : otherClassLoaders) {
                if (otherClassLoader == this) {
                    continue;
                }
                try {
                    return otherClassLoader.loadClass(name);
                } catch (ClassNotFoundException ignored) {
                }
            }
        }

        // Get class from ModularDiscordBot's class loader
        return getParent().loadClass(name);
    }
}

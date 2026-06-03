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
        synchronized (getClassLoadingLock(name)) {
            Class<?> clazz = findLoadedClass(name);
            if (clazz == null) {
                // Delegate JDK/system classes to parent first
                if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("sun.") || name.startsWith("jdk.") || name.startsWith("kotlin.")) {
                    clazz = getParent().loadClass(name);
                } else {
                    try {
                        clazz = findClass(name); // try own URLs first
                    } catch (ClassNotFoundException e) {
                        // Try other module class loaders
                        ClassLoader found = null;
                        synchronized (otherClassLoaders) {
                            for (ClassLoader otherClassLoader : otherClassLoaders) {
                                if (otherClassLoader == this) continue;
                                try {
                                    clazz = otherClassLoader.loadClass(name);
                                    found = otherClassLoader;
                                    break;
                                } catch (ClassNotFoundException ignored) {
                                }
                            }
                        }
                        if (found == null) {
                            clazz = getParent().loadClass(name); // fallback to parent
                        }
                    }
                }
            }
            if (resolve) {
                resolveClass(clazz);
            }
            return clazz;
        }
    }
}

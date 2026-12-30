package net.mika.mikamods.launch;

import net.mika.mikamods.access.AccessWidenerTransformer;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.security.CodeSigner;
import java.security.CodeSource;

/** Defines game, loader and mod classes itself, applying access wideners and then mixins. */
public final class MikaClassLoader extends URLClassLoader {
    // Shared with the launcher. Loading these twice would give two incompatible copies.
    private static final String[] PARENT_FIRST = {
            "java.", "javax.", "sun.", "com.sun.", "jdk.", "org.xml.", "org.w3c.",
            "org.apache.logging.", "org.lwjgl.", "org.objectweb.asm.", "org.spongepowered.asm.",
            "net.mika.mikamods.launch.", "net.mika.mikamods.bootstrap.", "net.mika.mikamods.loader.",
            "net.mika.mikamods.api.", "net.mika.mikamods.access."
    };

    private AccessWidenerTransformer widener;
    private IMixinTransformer mixins;

    MikaClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
    }

    void initTransformers() {
        widener = new AccessWidenerTransformer();
    }

    void setMixinTransformer(IMixinTransformer mixins) {
        this.mixins = mixins;
    }

    @Override
    public void addURL(URL url) {
        super.addURL(url);
    }

    public boolean isClassLoaded(String name) {
        synchronized (getClassLoadingLock(name)) {
            return findLoadedClass(name) != null;
        }
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> result = findLoadedClass(name);
            if (result == null) {
                result = isParentFirst(name) ? getParent().loadClass(name) : findClass(name);
            }
            if (resolve) resolveClass(result);
            return result;
        }
    }

    private static boolean isParentFirst(String name) {
        // Classes Mixin generates at runtime must be defined here
        if (name.startsWith("org.spongepowered.asm.synthetic.")) return false;
        for (String prefix : PARENT_FIRST) {
            if (name.startsWith(prefix)) return true;
        }
        return false;
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            URL url = findResource(name.replace('.', '/') + ".class");
            byte[] bytes = url == null ? null : widener.transform(name, read(url.openStream()));

            if (mixins != null) {
                bytes = bytes == null
                        ? mixins.generateClass(MixinEnvironment.getCurrentEnvironment(), name)
                        : mixins.transformClassBytes(name, name, bytes);
            }

            // Not in our jars: let the parent try
            if (bytes == null) return getParent().loadClass(name);

            definePackageFor(name);
            return defineClass(name, bytes, 0, bytes.length, codeSource(url));
        } catch (IOException e) {
            throw new ClassNotFoundException(name, e);
        }
    }

    /** Bytes as Mixin should see them: widened if asked, never mixed into. */
    byte[] getClassBytes(String name, boolean widen) throws IOException {
        InputStream in = getResourceAsStream(name.replace('.', '/') + ".class");
        if (in == null) return null;
        byte[] bytes = read(in);
        return widen ? widener.transform(name, bytes) : bytes;
    }

    @Override
    public URL getResource(String name) {
        URL own = findResource(name);
        return own != null ? own : super.getResource(name);
    }

    private void definePackageFor(String className) {
        int dot = className.lastIndexOf('.');
        if (dot == -1) return;
        String packageName = className.substring(0, dot);
        if (getPackage(packageName) == null) {
            definePackage(packageName, null, null, null, null, null, null, null);
        }
    }

    private static CodeSource codeSource(URL classUrl) throws IOException {
        if (classUrl == null) return null;
        URLConnection connection = classUrl.openConnection();
        URL location = connection instanceof JarURLConnection
                ? ((JarURLConnection) connection).getJarFileURL()
                : classUrl;
        return new CodeSource(location, (CodeSigner[]) null);
    }

    private static byte[] read(InputStream in) throws IOException {
        try (InputStream stream = in) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = stream.read(buffer)) != -1; ) bytes.write(buffer, 0, n);
            return bytes.toByteArray();
        }
    }
}

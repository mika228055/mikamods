package net.mika.mikamods.launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.launch.platform.container.ContainerHandleVirtual;
import org.spongepowered.asm.launch.platform.container.IContainerHandle;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.logging.LoggerAdapterConsole;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.IMixinTransformerFactory;
import org.spongepowered.asm.service.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;

/** Connects Mixin to MikaClassLoader. Found through META-INF/services. */
public final class MikaMixinService extends MixinServiceAbstract
        implements IClassProvider, IClassBytecodeProvider, IClassTracker {

    private static MikaClassLoader loader;
    private static MikaMixinService instance;

    public MikaMixinService() {
        instance = this;
    }

    static void configure(MikaClassLoader gameLoader) {
        loader = gameLoader;
    }

    static IMixinTransformer createTransformer() {
        return instance.getInternal(IMixinTransformerFactory.class).createTransformer();
    }

    @Override
    public String getName() {
        return "MikaMods";
    }

    @Override
    public boolean isValid() {
        return loader != null;
    }

    @Override
    protected ILogger createLogger(String name) {
        return new LoggerAdapterConsole(name);
    }

    @Override
    public IClassProvider getClassProvider() {
        return this;
    }

    @Override
    public IClassBytecodeProvider getBytecodeProvider() {
        return this;
    }

    @Override
    public IClassTracker getClassTracker() {
        return this;
    }

    @Override
    public ITransformerProvider getTransformerProvider() {
        return null;
    }

    @Override
    public IMixinAuditTrail getAuditTrail() {
        return null;
    }

    @Override
    public Collection<String> getPlatformAgents() {
        return Collections.emptyList();
    }

    @Override
    public IContainerHandle getPrimaryContainer() {
        return new ContainerHandleVirtual("mikamods");
    }

    @Override
    public InputStream getResourceAsStream(String name) {
        return loader.getResourceAsStream(name);
    }

    // Class provider

    @Override
    @Deprecated
    public URL[] getClassPath() {
        return loader.getURLs();
    }

    @Override
    public Class<?> findClass(String name) throws ClassNotFoundException {
        return loader.loadClass(name);
    }

    @Override
    public Class<?> findClass(String name, boolean initialize) throws ClassNotFoundException {
        return Class.forName(name, initialize, loader);
    }

    @Override
    public Class<?> findAgentClass(String name, boolean initialize) throws ClassNotFoundException {
        return Class.forName(name, initialize, MikaMixinService.class.getClassLoader());
    }

    // Bytecode provider

    @Override
    public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
        return getClassNode(name, true);
    }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
        byte[] bytes = loader.getClassBytes(name.replace('/', '.'), runTransformers);
        if (bytes == null) throw new ClassNotFoundException(name);
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.EXPAND_FRAMES);
        return node;
    }

    // Class tracker: lets Mixin report targets that were loaded too early

    @Override
    public boolean isClassLoaded(String className) {
        return loader.isClassLoaded(className);
    }

    @Override
    public void registerInvalidClass(String className) {
    }

    @Override
    public String getClassRestrictions(String className) {
        return "";
    }
}

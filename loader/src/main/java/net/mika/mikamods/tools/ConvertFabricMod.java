package net.mika.mikamods.tools;

import com.google.gson.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.jar.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts a released Fabric mod (intermediary names) into a MikaMods mod (yarn names).
 * Usage: ConvertFabricMod input.jar output.jar
 */
public final class ConvertFabricMod {
    private static final Pattern CLASS = Pattern.compile("net([/.])minecraft\\1class_\\d+(\\$class_\\d+)*");
    private static final Pattern MEMBER = Pattern.compile("\\b(method|field)_\\d+\\b");

    // intermediary -> named. Intermediary names are unique, so no class hierarchy is needed.
    private static final Map<String, String> CLASSES = new HashMap<>();
    private static final Map<String, String> MEMBERS = new HashMap<>();

    public static void main(String[] args) throws IOException {
        loadMappings();

        try (JarFile in = new JarFile(args[0]);
             JarOutputStream out = new JarOutputStream(Files.newOutputStream(Paths.get(args[1])))) {
            Enumeration<JarEntry> entries = in.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || name.endsWith(".SF") || name.endsWith(".RSA")) continue;

                byte[] data = read(in.getInputStream(entry));
                if (name.endsWith(".class")) {
                    data = remapClass(data);
                } else if (name.endsWith("refmap.json") || name.endsWith(".accesswidener")) {
                    data = remapText(new String(data, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
                }
                put(out, name, data);
            }

            JarEntry fabric = in.getJarEntry("fabric.mod.json");
            if (fabric == null) throw new IOException("Not a Fabric mod: fabric.mod.json is missing");
            JsonObject json = new JsonParser().parse(new String(read(in.getInputStream(fabric)), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            put(out, "mika.mod.json", convertMetadata(json).toString().getBytes(StandardCharsets.UTF_8));
        }
        System.out.println("Converted " + args[0] + " -> " + args[1]);
    }

    private static JsonObject convertMetadata(JsonObject fabric) {
        JsonObject mika = new JsonObject();
        mika.add("id", fabric.get("id"));
        mika.add("version", fabric.get("version"));
        if (fabric.has("environment")) mika.add("environment", fabric.get("environment"));
        if (fabric.has("accessWidener")) mika.add("accessWidener", fabric.get("accessWidener"));

        if (fabric.has("entrypoints")) {
            JsonObject points = fabric.getAsJsonObject("entrypoints");
            for (String key : new String[]{"client", "main"}) {
                if (!points.has(key)) continue;
                JsonElement first = points.getAsJsonArray(key).get(0);
                mika.add("main", first.isJsonObject() ? first.getAsJsonObject().get("value") : first);
                break;
            }
        }

        JsonArray mixins = new JsonArray();
        if (fabric.has("mixins")) {
            for (JsonElement el : fabric.getAsJsonArray("mixins")) {
                mixins.add(el.isJsonObject() ? el.getAsJsonObject().get("config") : el);
            }
        }
        mika.add("mixins", mixins);
        return mika;
    }

    private static byte[] remapClass(byte[] data) {
        ClassWriter writer = new ClassWriter(0);
        new ClassReader(data).accept(new ClassRemapper(writer, new Remapper() {
            @Override
            public String map(String name) {
                return CLASSES.getOrDefault(name, name);
            }

            @Override
            public String mapMethodName(String owner, String name, String desc) {
                return MEMBERS.getOrDefault(name, name);
            }

            @Override
            public String mapInvokeDynamicMethodName(String name, String desc) {
                return MEMBERS.getOrDefault(name, name);
            }

            @Override
            public String mapFieldName(String owner, String name, String desc) {
                return MEMBERS.getOrDefault(name, name);
            }

            @Override
            public Object mapValue(Object value) {
                // Strings cover targets written inside mixin annotations
                return value instanceof String ? remapText((String) value) : super.mapValue(value);
            }
        }), 0);
        return writer.toByteArray();
    }

    private static String remapText(String text) {
        // The access widener header must say which names the file now uses
        text = text.replaceFirst("^(accessWidener\\s+v1\\s+)intermediary", "$1named");
        // The loader's widener reader splits on single spaces
        if (text.startsWith("accessWidener")) text = text.replaceAll("[ \\t]+", " ");

        Matcher m = CLASS.matcher(text);
        StringBuffer classes = new StringBuffer();
        while (m.find()) {
            String key = m.group().replace('.', '/');
            String named = CLASSES.getOrDefault(key, key);
            if (m.group(1).equals(".")) named = named.replace('/', '.');
            m.appendReplacement(classes, Matcher.quoteReplacement(named));
        }
        m.appendTail(classes);

        m = MEMBER.matcher(classes);
        StringBuffer result = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(result, Matcher.quoteReplacement(MEMBERS.getOrDefault(m.group(), m.group())));
        }
        m.appendTail(result);
        return result.toString();
    }

    private static void loadMappings() throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                ConvertFabricMod.class.getResourceAsStream("/yarn.tiny"), StandardCharsets.UTF_8))) {
            List<String> header = Arrays.asList(reader.readLine().split("\t"));
            int from = header.indexOf("intermediary") - 1; // column after the "v1" marker
            int to = header.indexOf("named") - 1;

            for (String line; (line = reader.readLine()) != null; ) {
                String[] p = line.split("\t");
                if (p[0].equals("CLASS")) {
                    CLASSES.put(p[1 + from], p[1 + to]);
                } else if (p[0].equals("METHOD") || p[0].equals("FIELD")) {
                    // TYPE, owner, descriptor, then one name per namespace
                    MEMBERS.put(p[3 + from], p[3 + to]);
                }
            }
        }
    }

    private static void put(JarOutputStream out, String name, byte[] data) throws IOException {
        out.putNextEntry(new JarEntry(name));
        out.write(data);
        out.closeEntry();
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

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import org.jf.dexlib2.Opcode;
import org.jf.dexlib2.DexFileFactory;
import org.jf.dexlib2.Opcodes;
import org.jf.dexlib2.iface.ClassDef;
import org.jf.dexlib2.iface.DexFile;
import org.jf.dexlib2.iface.Method;
import org.jf.dexlib2.immutable.ImmutableClassDef;
import org.jf.dexlib2.immutable.ImmutableMethod;
import org.jf.dexlib2.immutable.ImmutableMethodImplementation;
import org.jf.dexlib2.immutable.instruction.ImmutableInstruction10x;
import org.jf.dexlib2.immutable.instruction.ImmutableInstruction35c;
import org.jf.dexlib2.immutable.reference.ImmutableMethodReference;
import org.jf.dexlib2.writer.pool.DexPool;
import org.jf.dexlib2.writer.io.FileDataStore;

public final class MergeSettings {
    static boolean changed(String type) {
        return type.startsWith("Lorg/essenziale/runtime/SettingsExtras") || type.startsWith("Lorg/essenziale/runtime/SettingsHome")
                || type.startsWith("Lorg/essenziale/runtime/SettingsDownloads");
    }
    public static void main(String[] args) throws Exception {
        DexFile original = DexFileFactory.loadDexFile(new File(args[0]), Opcodes.forApi(35));
        DexFile compiled = DexFileFactory.loadDexFile(new File(args[1]), Opcodes.forApi(35));
        DexPool pool = new DexPool(original.getOpcodes());
        int kept=0, removed=0, added=0, routed=0;
        for (ClassDef clazz : original.getClasses()) {
            if (changed(clazz.getType())) { removed++; continue; }
            if (clazz.getType().equals("Lorg/essenziale/runtime/ExtraHomeSites;")) {
                ArrayList<Method> methods = new ArrayList<>();
                for (Method method : clazz.getMethods()) {
                    if (method.getName().equals("routeSystemDownload")) {
                        ImmutableMethodReference target = new ImmutableMethodReference("Lorg/essenziale/runtime/SettingsDownloads;", "routeSystemDownload",
                                Arrays.asList("Landroid/app/DownloadManager$Request;", "Ljava/lang/String;", "Ljava/lang/String;"), "V");
                        ImmutableMethodImplementation code = new ImmutableMethodImplementation(3, Arrays.asList(
                                new ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, target),
                                new ImmutableInstruction10x(Opcode.RETURN_VOID)), Collections.emptyList(), Collections.emptyList());
                        method = new ImmutableMethod(method.getDefiningClass(), method.getName(), method.getParameters(), method.getReturnType(),
                                method.getAccessFlags(), method.getAnnotations(), method.getHiddenApiRestrictions(), code);
                        routed++;
                    }
                    methods.add(method);
                }
                clazz = new ImmutableClassDef(clazz.getType(), clazz.getAccessFlags(), clazz.getSuperclass(), clazz.getInterfaces(),
                        clazz.getSourceFile(), clazz.getAnnotations(), clazz.getFields(), methods);
            }
            pool.internClass(clazz); kept++;
        }
        for (ClassDef clazz : compiled.getClasses()) {
            if (!changed(clazz.getType())) throw new IllegalStateException("Unexpected class " + clazz.getType());
            pool.internClass(clazz); added++;
        }
        if (removed < 5 || added < 8 || routed != 1) throw new IllegalStateException("Unexpected merge counts: " + removed + " / " + added + " / " + routed);
        FileDataStore output = new FileDataStore(new File(args[2]));
        try { pool.writeTo(output); } finally { output.close(); }
        System.out.println("Kept="+kept+" replaced="+removed+" added="+added+" downloadRoute="+routed);
    }
}

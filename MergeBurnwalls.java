import java.io.File;
import org.jf.dexlib2.DexFileFactory;
import org.jf.dexlib2.Opcodes;
import org.jf.dexlib2.iface.ClassDef;
import org.jf.dexlib2.iface.DexFile;
import org.jf.dexlib2.writer.pool.DexPool;
import org.jf.dexlib2.writer.io.FileDataStore;

public final class MergeBurnwalls {
    private static final String TYPE = "Lorg/essenziale/runtime/RobewareAdblock;";
    public static void main(String[] args) throws Exception {
        DexFile original = DexFileFactory.loadDexFile(new File(args[0]), Opcodes.forApi(35));
        DexFile compiled = DexFileFactory.loadDexFile(new File(args[1]), Opcodes.forApi(35));
        DexPool pool = new DexPool(original.getOpcodes());
        int kept=0, removed=0, added=0;
        for (ClassDef clazz : original.getClasses()) {
            if (TYPE.equals(clazz.getType())) { removed++; continue; }
            pool.internClass(clazz); kept++;
        }
        for (ClassDef clazz : compiled.getClasses()) {
            if (!TYPE.equals(clazz.getType())) throw new IllegalStateException("Unexpected class " + clazz.getType());
            pool.internClass(clazz); added++;
        }
        if (removed != 1 || added != 1) throw new IllegalStateException("Unexpected merge counts");
        FileDataStore output = new FileDataStore(new File(args[2]));
        try { pool.writeTo(output); } finally { output.close(); }
        System.out.println("Kept="+kept+" replaced="+removed+" added="+added);
    }
}

import javax.tools.*;
import java.util.*;
import java.io.*;

public class CompileChecker {
    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);
        
        List<File> javaFiles = new ArrayList<>();
        findJavaFiles(new File("src"), javaFiles);
        
        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(javaFiles);
        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, Arrays.asList("-d", "out", "-encoding", "UTF-8"), null, compilationUnits);
        
        boolean success = task.call();
        System.out.println("Compilation Success: " + success);
        for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
            System.out.println("---");
            System.out.println("Kind: " + diagnostic.getKind());
            System.out.println("File: " + (diagnostic.getSource() != null ? diagnostic.getSource().getName() : "null"));
            System.out.println("Line: " + diagnostic.getLineNumber());
            System.out.println("Msg: " + diagnostic.getMessage(Locale.ENGLISH));
        }
    }
    static void findJavaFiles(File dir, List<File> files) {
        File[] children = dir.listFiles();
        if (children != null) {
            for (File f : children) {
                if (f.isDirectory()) findJavaFiles(f, files);
                else if (f.getName().endsWith(".java")) files.add(f);
            }
        }
    }
}

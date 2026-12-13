import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.tree.*;
import com.sun.source.util.*;

/** Parser-only audit; detects syntax errors and repeated method signatures in one class. */
public class JavaSyntaxAudit {
    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<File> files = new ArrayList<>();
        try (var walk = Files.walk(Path.of(args[0]))) {
            walk.filter(p->p.toString().endsWith(".java")).forEach(p->files.add(p.toFile()));
        }
        int[] duplicates={0}, methods={0};
        try(var fm=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8)){
            JavacTask task=(JavacTask)compiler.getTask(null,fm,diagnostics,List.of("-proc:none"),null,fm.getJavaFileObjectsFromFiles(files));
            for(CompilationUnitTree unit:task.parse()) new TreeScanner<Void,Void>(){
                @Override public Void visitClass(ClassTree tree,Void v){
                    Set<String> signatures=new HashSet<>();
                    for(Tree member:tree.getMembers())if(member instanceof MethodTree m){
                        methods[0]++;
                        String sig=m.getName()+"("+m.getParameters().stream().map(p->p.getType().toString()).reduce((a,b)->a+","+b).orElse("")+")";
                        if(!signatures.add(sig)){duplicates[0]++;System.err.println(unit.getSourceFile().getName()+": "+tree.getSimpleName()+" "+sig);}
                    }
                    return super.visitClass(tree,v);
                }
            }.scan(unit,null);
        }
        long errors=diagnostics.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).count();
        diagnostics.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).forEach(System.err::println);
        System.out.printf("Java files=%d, methods=%d, duplicate signatures=%d, syntax errors=%d%n",files.size(),methods[0],duplicates[0],errors);
        if(errors+duplicates[0]>0)System.exit(1);
    }
}

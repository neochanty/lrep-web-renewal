import java.io.FileOutputStream;
import java.io.FileDescriptor;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Test child for ProcessGatewayTest, run with the JDK's single-file source launcher from a folder whose name has
 * spaces and shell characters. Not compiled with the project (it lives in test resources).
 *
 * Modes: echo ARGS... | cwd | env NAME | sleep MILLIS | exit CODE | spam LINES
 */
public class Child {
    public static void main(String[] args) throws Exception {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8);
        switch (args[0]) {
            case "echo" -> {
                for (int i = 1; i < args.length; i++) {
                    out.println("<" + args[i] + ">");
                }
            }
            case "cwd" -> out.println(System.getProperty("user.dir"));
            case "env" -> {
                String v = System.getenv(args[1]);
                out.println(v == null ? "<unset>" : v);
            }
            case "sleep" -> {
                out.println("started");
                Thread.sleep(Long.parseLong(args[1]));
                out.println("woke");
            }
            case "exit" -> {
                out.println("out line");
                err.println("err line");
                System.exit(Integer.parseInt(args[1]));
            }
            case "spam" -> {
                int n = Integer.parseInt(args[1]);
                for (int i = 0; i < n; i++) {
                    out.println("line " + i);
                }
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}

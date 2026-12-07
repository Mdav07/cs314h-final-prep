import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Test runner that works the same on Mac, Linux and Windows. Needs Java 11 or newer (a JDK).
 *
 *   java Run.java                      every topic, one line each
 *   java Run.java IntList              one topic, every test listed
 *   java Run.java IntList --solutions  run the tests against the reference solution instead
 *
 * Each topic compiles on its own, so a half-finished file never breaks the others.
 * test.sh (Mac/Linux) and test.bat (Windows) just call this.
 */
public class Run {
    static final String JUNIT = "lib/junit-platform-console-standalone-1.14.4.jar";
    static final String[] TOPICS = {
        "IntList", "IntTree", "BST", "MinHeap", "HeapApplications", "ChainingHashSet",
        "ProbingHashSet", "Backtracking", "Graph", "Huffman", "AVLTree", "TreeDrills",
        "ArrayQueue", "ListStack"
    };
    static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().startsWith("windows");

    public static void main(String[] args) throws Exception {
        if (!new File(JUNIT).exists()) {
            System.out.println("Run this from the repo's top folder (the one with README.md in it).");
            System.exit(1);
        }
        if (ToolProvider.getSystemJavaCompiler() == null) {
            System.out.println("No Java compiler found. Install a JDK (not just a JRE), version 11 or newer.");
            System.exit(1);
        }

        String src = "src";
        String topic = null;
        for (String arg : args) {
            if (arg.equals("--solutions")) {
                src = "solutions";
            } else {
                topic = findTopic(arg);
                if (topic == null) {
                    System.out.println("Unknown topic \"" + arg + "\". Topics: " + String.join(", ", TOPICS));
                    System.exit(1);
                }
            }
        }

        if (topic != null) {
            if (compile(src, topic)) {
                runOneTopic(src, topic);
            }
        } else {
            for (String t : TOPICS) {
                if (compile(src, t)) {
                    printSummary(src, t);
                }
            }
        }
    }

    //Lets people type "bst" or "intlist"
    static String findTopic(String name) {
        for (String t : TOPICS) {
            if (t.equalsIgnoreCase(name) || (t + "Test").equalsIgnoreCase(name)
                    || (t + ".java").equalsIgnoreCase(name)) {
                return t;
            }
        }
        return null;
    }

    static Path outputDir(String src, String topic) {
        return Paths.get("bin", src, topic);
    }

    //Compiles one topic and its test into bin/<src>/<topic>; prints the errors if it fails
    static boolean compile(String src, String topic) throws IOException {
        Path out = outputDir(src, topic);
        deleteRecursively(out);
        Files.createDirectories(out);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int result = compiler.run(null, errors, errors, "-nowarn", "-d", out.toString(), "-cp", JUNIT,
                src + "/" + topic + ".java", "test/" + topic + "Test.java");
        if (result == 0) {
            return true;
        }
        System.out.println("  " + topic + ": DOES NOT COMPILE");
        int shown = 0;
        for (String line : errors.toString().split("\\R")) {
            if (!line.startsWith("Note:") && shown < 20) {
                System.out.println("    " + line);
                shown++;
            }
        }
        return false;
    }

    static void deleteRecursively(Path dir) throws IOException {
        if (Files.exists(dir)) {
            try (Stream<Path> paths = Files.walk(dir)) {
                paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    //Runs JUnit in a separate JVM; a test that runs over 5 seconds (usually an infinite loop) fails instead of hanging
    static List<String> runJUnit(String src, String topic, String details) throws IOException, InterruptedException {
        String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        List<String> command = new ArrayList<>();
        command.add(java);
        command.add("-jar");
        command.add(JUNIT);
        command.add("execute");
        command.add("--disable-banner");
        command.add("--disable-ansi-colors");
        command.add("--details=" + details);
        if (WINDOWS) {
            command.add("--details-theme=ascii");
        }
        command.add("--config=junit.jupiter.execution.timeout.default=5s");
        command.add("--config=junit.jupiter.execution.timeout.thread.mode.default=SEPARATE_THREAD");
        command.add("-cp");
        command.add(outputDir(src, topic).toString());
        command.add("--select-class");
        command.add(topic + "Test");
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        process.waitFor();
        return lines;
    }

    //Keeps the test tree, failure messages, and stack lines from your own files; drops JUnit internals
    static void runOneTopic(String src, String topic) throws IOException, InterruptedException {
        Pattern noise = Pattern.compile(
                "^(Thanks|Test run finished|\\[ +\\d+ (containers|tests) (found|skipped|started|aborted)|\\s*$)"
                + "|JUnit (Platform Suite|Vintage)|containers (successful|failed)|MethodSource"
                + "|^\\s+(org\\.junit|org\\.opentest4j|java\\.base/|java\\.|jdk\\.|\\[\\.\\.\\.\\])");
        for (String line : runJUnit(src, topic, "tree")) {
            if (!noise.matcher(line).find()) {
                System.out.println(line);
            }
        }
    }

    static void printSummary(String src, String topic) throws IOException, InterruptedException {
        String output = String.join("\n", runJUnit(src, topic, "summary"));
        System.out.printf("  %-18s %3s passed  %3s failed%n", topic,
                count(output, "tests successful"), count(output, "tests failed"));
    }

    static String count(String output, String label) {
        Matcher m = Pattern.compile("(\\d+) " + label).matcher(output);
        if (m.find()) {
            return m.group(1);
        }
        return "0";
    }
}

package net.sf.jremoterun.utilities.nonjdk.idea.laumcherbuild;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class JavaEnvDump implements Runnable {


    public static void main(String[] args) {
        dumpEnv1();
    }

    public static void dumpEnv1() {
        new JavaEnvDump().run();
    }

    public char sep = '\n';

    private String[] propNames = {"java.home", "user.dir", "java.class.path", "sun.java.command"};
    public List<String> propNames2 = new ArrayList<>(Arrays.asList(propNames));

    public StringBuilder sb = new StringBuilder();

    public SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MMM-dd HH:mm");

    @Override
    public void run() {
        System.out.println(collectData());
    }

    public String collectData() {
        buildData();
        return sb.toString();
    }

    String findPid() {
        RuntimeMXBean compilationMXBean = ManagementFactory.getRuntimeMXBean();
        String name6 = compilationMXBean.getName();
        int i = name6.indexOf('@');
        if (i == -1) {
            return "Can't detect pid in : " + name6;
        } else {
            return name6.substring(0, i);
        }
    }

    public void buildData() {
        addLine("date=" + sdf.format(new Date()));
        String pid = findPid();
        addLine("pid=" + pid);


        for (String propName : propNames2) {
            dumpProp(propName);
        }
//        dumpProp("java.home");
//        dumpProp("user.dir");
//        dumpProp("java.class.path");
//        dumpProp("sun.java.command");
        RuntimeMXBean compilationMXBean = ManagementFactory.getRuntimeMXBean();
        List<String> inputArguments = compilationMXBean.getInputArguments();
        addLine("inputArguments=" + inputArguments);

    }


    void dumpProp(String propName) {
        String javaHome = System.getProperty(propName);
        addLine(propName + '=' + javaHome);
    }

    void addLine(String line) {
        sb.append(line).append(sep);
    }


}

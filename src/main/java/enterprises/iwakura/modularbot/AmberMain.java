package enterprises.iwakura.modularbot;

import enterprises.iwakura.amber.Amber;
import enterprises.iwakura.amber.BootstrapOptions;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class AmberMain {

    public static void main(String[] args) throws IOException, ClassNotFoundException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        System.out.println("Bootstrapping Modular Bot's dependencies...");
        Amber amber = Amber.classLoader();
        var dependencies = amber.bootstrap(BootstrapOptions.builder().downloaderThreadCount(16).build());
        Amber.createClassLoader(dependencies)
            .loadClass("enterprises.iwakura.modularbot.ModularBotMain")
            .getMethod("main", String[].class)
            .invoke(null, (Object) args);
    }
}

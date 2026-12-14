package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.model.*;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.nio.file.Files;
import java.nio.file.Path;


public class GymApplication {
    public static void main(String[] args) throws Exception {

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);

        Path baseDir = Files.createDirectories(Path.of("target", "tomcat"));

        tomcat.setBaseDir(baseDir.toAbsolutePath().toString());
        tomcat.getConnector().setProperty("address", "127.0.0.1");

        Context context = tomcat.addContext("", baseDir.toAbsolutePath().toString());

        AnnotationConfigWebApplicationContext applicationContext = new AnnotationConfigWebApplicationContext();

        applicationContext.register(AppConfig.class);

        DispatcherServlet dispatcherServlet = new DispatcherServlet(applicationContext);

        Tomcat.addServlet(context, "dispatcher", dispatcherServlet).setLoadOnStartup(1);

        context.addServletMappingDecoded("/", "dispatcher");

        tomcat.start();
        tomcat.getServer().await();
    }
}
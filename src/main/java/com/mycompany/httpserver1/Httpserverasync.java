package com.mycompany.httpserver1;

import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class Httpserverasync {
    private static Map<String, MethodHandler> services = new HashMap<>();

    private int port;
    private ExecutorService executor = Executors.newFixedThreadPool(8);

    public Httpserverasync(int port) {
        this.port = port;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server running on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class MethodHandler {
        Object controller;
        Method method;

        MethodHandler(Object controller, Method method) {
            this.controller = controller;
            this.method = method;
        }
    }

    public static void loadComponents(String[] args) {
        System.out.println("Loading components from " + args[0]);
        try {
            Class<?> c = Class.forName(args[0]);
            System.out.println("Loaded component: " + c.getName());


            if (c.isAnnotationPresent(RestController.class)) {
                Object controllerInstance = c.getDeclaredConstructor().newInstance();
                Method[] methods = c.getDeclaredMethods();


                System.out.println("Found " + methods.length + " methods");

                for (Method method : methods) {
                    if (method.isAnnotationPresent(GetMapping.class)) {
                        String mapping = method.getAnnotation(GetMapping.class).value();
                        System.out.println("Mapping found: " + mapping);

                        services.put(mapping, new MethodHandler(controllerInstance, method));
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             OutputStream out = clientSocket.getOutputStream()) {

            String line = in.readLine();
            if (line == null || line.isEmpty()) return;

            String[] parts = line.split(" ");
            String method = parts[0];
            String fullPath = parts[1];
            String path = fullPath.split("\\?")[0]; // quitamos query
            Map<String, String> queryParams = parseQuery(fullPath);

            HttpResponse response = new HttpResponse();

            MethodHandler handler = services.get(path);
            if (handler != null) {
                try {
                    Object result = invokeHandler(handler, queryParams);
                    response.setBody(result.toString());
                } catch (Exception e) {
                    response.setStatus(500);
                    response.setBody("500 Internal Server Error\n" + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                Path filePath = Paths.get(Service.getStaticFolder(), path);
                if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                    String content = Files.readString(filePath);
                    response.setContentType(getMimeType(filePath.toString()));
                    response.setBody(content);
                } else {
                    response.setStatus(404);
                    response.setBody("404 Not Found");
                }
            }

            out.write(response.build().getBytes());
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Object invokeHandler(MethodHandler handler, Map<String, String> queryParams) throws Exception {
        Method method = handler.method;
        Object controller = handler.controller;

        Parameter[] parameters = method.getParameters();
        Object[] args = new Object[parameters.length];

        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].isAnnotationPresent(RequestParam.class)) {
                RequestParam rp = parameters[i].getAnnotation(RequestParam.class);
                String value = queryParams.getOrDefault(rp.value(), rp.defaultValue());
                args[i] = value; // Por ahora soportamos solo String
            }
        }

        return method.invoke(controller, args);
    }

    private Map<String, String> parseQuery(String fullPath) {
        Map<String, String> query = new HashMap<>();
        if (fullPath.contains("?")) {
            String q = fullPath.split("\\?", 2)[1];
            for (String param : q.split("&")) {
                String[] kv = param.split("=");
                if (kv.length == 2) {
                    query.put(kv[0], kv[1]);
                } else if (kv.length == 1) {
                    query.put(kv[0], "");
                }
            }
        }
        return query;
    }

    private String getMimeType(String filename) {
        if (filename.endsWith(".html")) return "text/html";
        if (filename.endsWith(".css")) return "text/css";
        if (filename.endsWith(".js")) return "application/javascript";
        return "text/plain";
    }
}

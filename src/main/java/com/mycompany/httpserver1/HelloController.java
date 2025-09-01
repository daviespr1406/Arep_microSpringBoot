package com.mycompany.httpserver1;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public static String index() {
        return "Greetings from Spring Boot!";
    }


}
